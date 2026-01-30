import pandas as pd
import numpy as np
from collections import defaultdict
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import GradientBoostingRegressor

# 主函数
def extract_high_value_tags(df: pd.DataFrame):
    """
    功能：主入口函数，统筹完成高价值Tag提取的全流程
    """
    # ===================== 常量配置（集中管理，便于后续维护与参数调优） =====================
    REQUIRED_COLS = ['userTags', 'teamTags', 'userName', 'teamName', 'msgContent']  # 必要列清单
    MODEL_RANDOM_STATE = 42  # 模型随机种子（行业常用值，保证结果可复现）
    MODEL_N_ESTIMATORS = 100  # 梯度提升回归树数量（平衡精度与效率）
    DATA_THRESHOLD = 5  # 模型训练最小数据量阈值（有效Tag数≥5时才训练模型）
    FEATURE_WEIGHTS = [0.3, 0.2, 0.2, 0.3]  # 特征加权权重（总频次与稀有度权重最高）

    # 步骤1：输入校验
    # 检查必要列是否齐全，缺失则抛出详细异常信息
    missing_cols = [col for col in REQUIRED_COLS if col not in df.columns]
    if missing_cols:
        raise ValueError(
            f"输入DataFrame缺少必要列：{', '.join(missing_cols)}。\n"
            f"要求的必要列清单：{', '.join(REQUIRED_COLS)}"
        )

    # 步骤2：数据预处理
    # deep=True：深度拷贝，复制DataFrame的所有数据与结构，不与原数据共享内存
    df_processed = df.copy(deep=True)

    # 2.2 Tag格式统一（调用辅助方法，将字符串列表转换为实际Python列表）
    # 处理用户Tag
    df_processed['userTags'] = df_processed['userTags'].apply(convert_tag_list)
    # 处理团队Tag
    df_processed['teamTags'] = df_processed['teamTags'].apply(convert_tag_list)

    # 2.3 消息内容清洗（过滤空消息，避免无效数据干扰统计结果）
    # 步骤：1. 空值填充为空字符串 2. 去除字符串首尾空格 3. 过滤掉空消息行 4. 重置索引
    df_processed['msgContent'] = df_processed['msgContent'].fillna('')  # 空值填充
    df_processed = df_processed[df_processed['msgContent'].str.strip() != '']  # 过滤空消息
    df_processed = df_processed.reset_index(drop=True)  # 重置索引，便于后续遍历

    # 2.4 计算辅助统计数据（总用户数、总团队数，用于计算Tag稀有度）
    total_users = df_processed['userName'].nunique()  # 去重统计总用户数
    total_teams = df_processed['teamName'].nunique()  # 去重统计总团队数

    # 步骤3：调用通用Tag处理方法，分别处理用户Tag和团队Tag
    # 3.1 处理用户Tag
    user_tag_result = _process_generic_tags(
        df_processed=df_processed,
        tag_col='userTags',
        entity_col='userName',
        total_entities=total_users,
        model_random_state=MODEL_RANDOM_STATE,
        model_n_estimators=MODEL_N_ESTIMATORS,
        data_threshold=DATA_THRESHOLD,
        feature_weights=FEATURE_WEIGHTS,
    )

    # 3.2 处理团队Tag
    team_tag_result = _process_generic_tags(
        df_processed=df_processed,
        tag_col='teamTags',
        entity_col='teamName',
        total_entities=total_teams,
        model_random_state=MODEL_RANDOM_STATE,
        model_n_estimators=MODEL_N_ESTIMATORS,
        data_threshold=DATA_THRESHOLD,
        feature_weights=FEATURE_WEIGHTS,
    )

    # 步骤4：整合最终结果（结构化整理，提升结果可读性）
    final_result = {
        'userTagDetail': user_tag_result['detail'],
        'userFeatureImportance': user_tag_result['featureImportance'],
        'teamTagDetail': team_tag_result['detail'],
        'teamFeatureImportance': team_tag_result['featureImportance']
    }

    # 直接返回适配Java的结构化字典
    return final_result

def convert_tag_list(tag_str):
    """
    功能：统一Tag格式，将字符串格式列表转换为数组
    """
    return eval(tag_str)



# ===================== 核心方法2：通用Tag处理（统一处理用户/团队Tag，消除冗余） =====================
def _process_generic_tags(
        df_processed: pd.DataFrame,
        tag_col: str,
        entity_col: str,
        total_entities: int,
        model_random_state: int,
        model_n_estimators: int,
        data_threshold: int,
        feature_weights: list,
):
    """
    功能：统一处理用户Tag/团队Tag，完成特征提取、价值量化、高价值Tag筛选
    输入参数详解：
    - df_processed: 预处理后的干净DataFrame（无空消息、Tag格式统一）
    - tag_col: 待处理的Tag列名（仅支持'userTags'或'teamTags'）
    - entity_col: 对应的实体列名（仅支持'userName'或'teamName'）
    - total_entities: 总实体数（总用户数/总团队数，用于计算Tag稀有度）
    - model_random_state: 模型随机种子（保证结果可复现）
    - model_n_estimators: 梯度提升回归树数量（控制模型复杂度与精度）
    - data_threshold: 模型训练最小数据量阈值（低于该值直接用频次作为价值得分）
    - feature_weights: 特征加权权重（用于构建目标变量，权重和需为1）
    输出：结构化Tag分析结果
    """
    # 1. 初始化数据存储容器（避免键不存在报错，提升数据处理便捷性）
    # tag_features: 存储每个Tag的多维度特征（key=Tag名称，value=特征字典）
    tag_features = defaultdict(dict)
    # tag_entities: 存储每个Tag关联的去重实体（key=Tag名称，value=实体集合）
    # 用set自动去重，无需额外处理重复用户/团队
    tag_entities = defaultdict(set)

    # 2. 遍历数据，累计Tag基础数据（统计出现频次与关联实体）
    # 核心作用：为后续构建多维度特征提供原始数据
    for _, row in df_processed.iterrows():
        # 提取当前行的Tag列表（已预处理为标准列表格式）
        tag_list = row[tag_col]

        # 过滤无效Tag列表（空列表、非列表格式，避免无效遍历）
        if not tag_list or not isinstance(tag_list, list):
            continue

        # 遍历当前行的每个Tag，累计基础数据
        for tag in tag_list:
            # 过滤空Tag（如''、None），避免无效统计
            if not tag:
                continue

            # 2.1 累计Tag出现总频次（total_quantity）：每出现1次加1
            tag_features[tag]['total_quantity'] = tag_features[tag].get('total_quantity', 0) + 1

            # 2.2 记录Tag关联的实体（自动去重，无需额外判断）
            tag_entities[tag].add(row[entity_col])

    # 3. 构建Tag多维度特征（基于基础数据衍生，为价值量化提供支撑）
    # 每个Tag最终包含4个核心特征，覆盖「频次、受众、依赖度、独特性」
    for tag in tag_features:
        # 提取当前Tag的基础统计数据
        entity_count = len(tag_entities[tag])  # 关联实体数量（去重后）
        total_quantity = tag_features[tag]['total_quantity']  # 总出现频次

        # 3.1 关联实体数（related_entity_count）：反映Tag的受众广度
        # 数值越大，说明使用该Tag的用户/团队越多
        tag_features[tag]['related_entity_count'] = entity_count

        # 3.2 单个实体平均使用频次（avg_entity_quantity）：反映Tag的依赖度
        # 公式：总频次 ÷ 关联实体数（避免除零错误，实体数为0时赋值0.0）
        if entity_count > 0:
            avg_quantity = round(total_quantity / entity_count, 2)
        else:
            avg_quantity = 0.0
        tag_features[tag]['avg_entity_quantity'] = avg_quantity

        # 3.3 Tag稀有度（tag_rarity）：反映Tag的独特性
        # 公式：关联实体数 ÷ 总实体数（避免除零错误，总实体数为0时赋值0.0）
        # 数值越小，说明Tag越独特，辨识度越高
        if total_entities > 0:
            tag_rarity = round(entity_count / total_entities, 4)
        else:
            tag_rarity = 0.0
        tag_features[tag]['tag_rarity'] = tag_rarity

    # 4. 转换为DataFrame并预处理（便于后续数据排序、模型训练等操作）
    # 4.1 嵌套字典转换为DataFrame（index为Tag名称，列为各特征）
    tag_df = pd.DataFrame.from_dict(tag_features, orient='index').reset_index()
    tag_df.rename(columns={'index': 'tagName'}, inplace=True)

    # 4.3 无有效Tag时，返回空结果（避免后续流程报错，保证鲁棒性）
    if tag_df.empty:
        return {
            'featureImportance': [],
            'detail': []
        }

    # 4.4 填充空值（避免模型训练时因空值报错，统一填充为0.0）
    tag_df = tag_df.fillna(0.0)

    # 4.5 构建特征矩阵（提取4个核心特征，作为模型输入数据）
    feature_cols = ['total_quantity', 'related_entity_count', 'avg_entity_quantity', 'tag_rarity']
    X = tag_df[feature_cols].values

    # 5. 价值得分计算（分2种场景，保证数据量不足时结果的合理性）
    # 价值得分（value_score）：量化Tag价值的核心指标，数值越大价值越高
    if len(X) < data_threshold:
        # 场景1：数据量不足（有效Tag数低于阈值），直接用总频次作为价值得分
        # 原因：数据量过少时，模型训练无意义，结果失真，采用简单有效规则
        tag_df['valueScore'] = tag_df['total_quantity']
        tag_df['valueGrade'] = 'High Value'  # 数据量不足时，统一标记为高价值
        feature_importance = []  # 无模型训练，无特征重要性数据
    else:
        # 场景2：数据量充足，采用「标准化+梯度提升回归」量化价值得分（更精准）
        # 5.1 数据标准化（消除量纲差异，避免某一特征主导模型结果）
        # 标准化公式：X_scaled = (X - 特征均值) / 特征标准差
        # 转换后数据服从「均值为0，标准差为1」的标准正态分布
        scaler = StandardScaler()
        X_scaled = scaler.fit_transform(X)

        # 5.2 构建加权目标变量（y）：为梯度提升回归提供参考标签
        # 公式：y = w1×total_quantity + w2×related_entity_count + w3×avg_entity_quantity + w4×tag_rarity
        # 其中w1-w4为feature_weights，权重和为1，体现不同特征的重要性
        y = np.dot(X, feature_weights)

        # 5.3 梯度提升回归模型训练与预测（量化Tag价值得分）
        # 选择梯度提升回归的原因：处理非线性数据能力强，预测精度高，不易过拟合
        gbr = GradientBoostingRegressor(
            n_estimators=model_n_estimators,  # 回归树数量，控制模型复杂度
            random_state=model_random_state  # 随机种子，保证结果可复现
        )
        gbr.fit(X_scaled, y)  # 模型训练：学习特征与目标变量的映射关系

        # 预测每个Tag的价值得分，保留4位小数，提升结果可读性
        tag_df['valueScore'] = np.round(gbr.predict(X_scaled), 4).tolist()

        # 5.4 价值等级划分（将连续得分转换为离散等级，更直观）
        # 采用等频分箱，将得分划分为3个等级：Low Value（低）、Medium Value（中）、High Value（高）
        y_class = pd.cut(y, bins=3, labels=['Low Value', 'Medium Value', 'High Value']).astype(str)
        tag_df['valueGrade'] = y_class

        # 5.5 提取特征重要性（反映各特征对Tag价值得分的贡献度，便于后续优化）
        feature_importance = [
            {
                'featureName': col,
                'importanceScore': round(score, 4)  # 保留4位小数，提升可读性
            }
            for col, score in zip(feature_cols, gbr.feature_importances_)
        ]

    # 提取部分返回
    detail = tag_df.to_dict('records')

    # 8. 整理并返回结构化结果
    return {
        'featureImportance': feature_importance,
        'detail': detail
    }


