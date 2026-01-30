from datetime import datetime
import pandas as pd
from prophet import Prophet


def process_and_forecast(df, predict_days=7):
    """
    预测未来天数，默认7天
    """
    # 数据聚合：按日期分组，统计每日消息条数（生成daily_count，核心步骤）
    daily_df = df.groupby('date').size().reset_index(name='daily_count')

    # 校验聚合后数据是否为空，避免后续报错
    if daily_df.empty:
        raise ValueError("数据聚合后为空，无法进行预测")

    # 日期标准化
    daily_df['date'] = pd.to_datetime(daily_df['date'])
    # 生成连续日期
    start_date = daily_df['date'].min()
    end_date = pd.Timestamp(datetime.now().date())
    full_date_range = pd.date_range(start=start_date, end=end_date, freq='D')
    full_date_df = pd.DataFrame({'date': full_date_range})
    # 合并填充缺失值
    daily_df_complete = pd.merge(full_date_df, daily_df, on='date', how='left')
    daily_df_complete['daily_count'] = daily_df_complete['daily_count'].fillna(0).astype(int)


    # 异常值处理（箱线图法）
    Q1 = daily_df_complete['daily_count'].quantile(0.25)
    Q3 = daily_df_complete['daily_count'].quantile(0.75)
    IQR = Q3 - Q1
    lower_bound = Q1 - 1.5 * IQR
    upper_bound = Q3 + 1.5 * IQR

    daily_df_complete['daily_count'] = daily_df_complete['daily_count'].apply(
        lambda x: max(lower_bound, min(x, upper_bound)) if not pd.isna(x) else 0
    )
    daily_df_complete['daily_count'] = daily_df_complete['daily_count'].astype(int)

    # 配Prophet模型格式
    prophet_df = daily_df_complete.rename(columns={'date': 'ds', 'daily_count': 'y'})

    # 初始化并训练Prophet模型
    model = Prophet(
        yearly_seasonality=False,
        weekly_seasonality=True,
        daily_seasonality=False,
        seasonality_mode='additive'
    )
    model.fit(prophet_df)

    # 执行预测
    future = model.make_future_dataframe(periods=predict_days, freq='D')
    forecast = model.predict(future)

    # 预测结果后处理
    # 提取核心结果
    result_df = forecast[['ds', 'yhat']].copy()

    # 非负化处理
    result_df['yhat'] = result_df['yhat'].apply(lambda x: max(0, x))

    # 整数化处理
    result_df['yhat'] = result_df['yhat'].round().astype(int)

    # 合理性校验（不超过历史峰值的1.5倍）
    historical_peak = daily_df_complete['daily_count'].max()
    result_df['yhat'] = result_df['yhat'].apply(lambda x: min(x, int(historical_peak * 1.5)))

    # 筛选未来预测记录（排除历史数据）
    future_predict_df = result_df[result_df['ds'] > end_date].copy()

    # 格式化日期，方便展示
    future_predict_df['date'] = future_predict_df['ds'].dt.strftime('%Y-%m-%d')
    final_result = future_predict_df[['date', 'yhat']].rename(columns={'yhat': 'messageCount'})

    return final_result