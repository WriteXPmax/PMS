from sklearn.tree import DecisionTreeClassifier
import pandas as pd
import numpy as np
from datetime import datetime, timedelta

_MODEL_DATA_CONFIG = {
    # 模型训练：指定训练特征列
    "feature_cols": ["member_active_rate", "per_person_message_count", "valid_message_count", "total_members"],
    # 模型训练：决策树最大深度（防过拟合）
    "max_depth": 3,
    # 模型训练：随机种子（保证结果可复现）
    "random_state": 42,
    # 业务统计：默认统计天数（方法默认值来源）
    "stat_days": 30,
    # 排序：活跃队伍默认排序维度（降序）
    "sort_dimension": "member_active_rate_desc",
    # 返回：最多返回活跃队伍数量
    "top_n_active_teams": 10
}


def process_team_active(df, team_user_count=None, stat_days=None):
    """
    仅返回核心活跃队伍字段，删除次要字段，支持自定义统计天数和队伍总数
    """
    # 1. 处理统计天数：若未传入自定义值，使用配置中的默认值
    if stat_days is None:
        stat_days = _MODEL_DATA_CONFIG['stat_days']

    # 2. 处理队伍总数：兜底默认10（避免无效值）
    if team_user_count is None or not isinstance(team_user_count, int) or team_user_count <= 0:
        team_user_count = 10

    # 3. 训练模型
    trained_model = _train_model_with_df(df, stat_days, team_user_count)  # 传递队伍总数

    # 4. 初始化变量
    all_team_data = []
    stat_start = datetime.now() - timedelta(days=stat_days)

    # 5. 按队伍分组预测
    for team_id, group_df in df.groupby("teamId"):
        team_info = {
            "teamId": team_id,
            "teamName": group_df.get("teamName", pd.Series(['未知队伍'])).iloc[0],
            "total_members": team_user_count,  # 使用传入的队伍总数
            "message_records": group_df.to_dict('records')
        }

        team_feature_tuple = _calculate_team_features(team_info, stat_start)
        model_features = team_feature_tuple[-1]

        try:
            team_status = "活跃" if _predict_team_status(trained_model, model_features) == 1 else "不活跃"
        except Exception as e:
            team_status = "无法分类"
            classify_error = f"分类失败：{str(e)}"

        # 构造队伍详情（新增返回队伍总数）
        team_item = {
            "teamId": team_feature_tuple[0],
            "teamName": team_feature_tuple[1],
            "teamUserCount": team_user_count,  # 新增：返回队伍总数
            "activeMemberCount": team_feature_tuple[3],
            "validMessageCount": team_feature_tuple[4],
            "perPersonMessageCount": float(team_feature_tuple[5]),
            "memberActiveRate": float(team_feature_tuple[6]),
        }
        if 'classifyError' in locals():
            team_item['classifyError'] = classify_error

        all_team_data.append(team_item)

    return all_team_data


def _train_model_with_df(df, stat_days, team_user_count):
    """内部方法：用df训练模型（接收传递过来的统计天数和队伍总数）"""
    if df.empty:
        raise Exception("传入的训练集df为空，无法训练模型")

    if "teamId" not in df.columns:
        raise Exception(f"df中缺少必要字段'teamId'，无法按队伍分组训练")

    train_data, stat_start = [], datetime.now() - timedelta(days=stat_days)

    for team_id, group_df in df.groupby("teamId"):
        total_members = team_user_count  # 使用传入的队伍总数
        records = group_df.to_dict('records')

        valid_msg, active_members = 0, set()
        for msg in records:
            try:
                send_time = pd.to_datetime(msg.get("sendTime", 0), unit='ms',
                                           utc=True).tz_convert(None)
            except (ValueError, TypeError):
                continue

            if send_time >= stat_start:
                valid_msg += 1
                active_members.add(msg.get('userName', 'unknown_user'))

        active_count = len(active_members)
        member_active_rate = active_count / total_members if total_members > 0 else 0.0
        per_person_msg = valid_msg / total_members if total_members > 0 else 0.0

        # 训练特征补充队伍总数，与配置的feature_cols对应
        train_data.append({
            "features": [
                round(member_active_rate, 4),
                round(per_person_msg, 2),
                valid_msg,
                total_members
            ],
            # 结合队伍规模优化标签规则
            "label": 1 if (
                    (total_members < 5 and member_active_rate >= 0.8 and per_person_msg >= 3.0)
                    or (total_members >= 5 and (member_active_rate >= 0.5 or per_person_msg >= 2.0))
            ) else 0
        })

    if not train_data:
        raise Exception("从df中提取的训练数据为空，无法训练模型")

    train_features = pd.DataFrame([item["features"] for item in train_data], columns=_MODEL_DATA_CONFIG['feature_cols'])
    train_labels = np.array([item["label"] for item in train_data])

    clf = DecisionTreeClassifier(max_depth=_MODEL_DATA_CONFIG['max_depth'],
                                 random_state=_MODEL_DATA_CONFIG['random_state'])
    return clf.fit(train_features, train_labels)


def _calculate_team_features(team_info, stat_start):
    """内部方法：计算单支队伍特征"""
    team_id = team_info.get("teamId", 'unknown_team')
    team_name = team_info.get("teamName", '未知队伍')
    total_members = team_info.get('total_members', 10)
    records = team_info.get('message_records', [])

    if total_members <= 0 or not records:
        return (team_id, team_name, 0, 0, 0.0, 0.0, 0.0, [], "无有效成员或消息记录", [0.0, 0.0, 0, 0])

    valid_msg, active_members = 0, set()
    for msg in records:
        try:
            send_time = pd.to_datetime(msg.get("sendTime", 0), unit='ms', utc=True).tz_convert(None)
        except (ValueError, TypeError):
            continue

        if send_time >= stat_start:
            valid_msg += 1
            active_members.add(msg.get('userName', 'unknown_user'))

    active_count = len(active_members)
    member_active_rate = round(active_count / total_members if total_members > 0 else 0.0, 4)
    per_person_msg = round(valid_msg / total_members if total_members > 0 else 0.0, 2)
    silence_rate = round(1 - (per_person_msg / 2) if per_person_msg <= 2 else 0.0, 4)

    # 模型特征补充队伍总数，保持维度一致
    model_features = [member_active_rate, per_person_msg, valid_msg, total_members]
    msg_status = "有有效消息" if valid_msg > 0 else "统计时间内无有效消息"

    return (team_id, team_name, total_members, active_count, valid_msg, per_person_msg,
            member_active_rate, silence_rate, list(active_members), msg_status, model_features)


def _predict_team_status(model, team_features):
    """内部方法：预测队伍状态"""
    predict_features = pd.DataFrame([team_features], columns=_MODEL_DATA_CONFIG['feature_cols'])
    return int(model.predict(predict_features)[0])


def _sort_active_teams(active_teams):
    """内部方法：活跃队伍排序"""
    sort_map = {
        "per_person_msg_desc": lambda x: -x['per_person_message_count'],
        "valid_msg_count_desc": lambda x: -x['valid_message_count'],
        "silence_rate_asc": lambda x: x['silence_rate'],
        "member_active_rate_desc": lambda x: -x['member_active_rate']
    }
    return sorted(active_teams,
                  key=sort_map.get(_MODEL_DATA_CONFIG['sort_dimension'], sort_map["member_active_rate_desc"]))