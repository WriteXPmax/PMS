from create_new_temp import create_new_temp
from flask import Flask, request, jsonify
import pandas as pd

from modules.message_ts_forecaster import process_and_forecast
from modules.team_active_classifier import process_team_active
from modules.tag_high_value_module import extract_high_value_tags

app = Flask(__name__)
create_new_temp()

@app.route('/pms/getMessageTrend', methods=['POST'])
def get_message_trend():
    message_list = request.get_json()
    df = pd.DataFrame(message_list)
    #预处理
    df.dropna()
    # 将时间戳转换为日期
    df['date'] = pd.to_datetime(df['sendTime'], unit='ms').dt.date
    df = df.drop(['id', "teamId", "userId","isDelete","sendTime"], axis=1)
    #按日期分组统计消息数目
    daily_message_count = df.groupby('date').size().reset_index(name='messageCount')
    # 将date列格式化为yyyy-mm-dd字符串
    daily_message_count['date'] = daily_message_count['date'].apply(
        lambda x: x.strftime('%Y-%m-%d')
    )
    result = daily_message_count.to_dict('records')

    return result

@app.route('/pms/getPreMessageCount', methods=['POST'])
def get_pre_message_count():
    message_list = request.get_json()
    df = pd.DataFrame(message_list)
    # 预处理
    df.dropna()
    # 将时间戳转换为日期
    df['date'] = pd.to_datetime(df['sendTime'], unit='ms').dt.date
    df = df.drop(['id', "teamId", "userId","isDelete","sendTime"], axis=1)

    # 调用独立模型完成预测
    predict_result = process_and_forecast(df)

    # 转换成数组
    result = predict_result.to_dict('records')

    return result

@app.route('/pms/getTeamActiveStatus', methods=['POST'])
def get_team_active_status():
    message_list = request.get_json()
    data = message_list['data']
    team_user_count = message_list['teamUserCount']
    df = pd.DataFrame(data)
    processed_result = process_team_active(df,team_user_count)

    if not processed_result: return jsonify([])
    return jsonify(processed_result)

@app.route('/pms/getActiveUser',methods=['POST'])
def get_active_user():
    message_list = request.get_json()
    df = pd.DataFrame(message_list)
    # 预处理
    df.dropna()
    # 将时间戳转换为日期
    df['date'] = pd.to_datetime(df['sendTime'], unit='ms').dt.date
    # 按用户的id统计消息数目
    message_count = df.groupby(['userId','userName']).size().reset_index(name='msgCount')
    message_count = message_count.sort_values(by='msgCount', ascending=False)
    result = message_count.to_dict('records')

    return result


@app.route('/pms/getHighValueTags', methods=['POST'])
def get_high_value_tags():
    message_list = request.get_json()
    df = pd.DataFrame(message_list)

    result = extract_high_value_tags(df)
    return result




if __name__ == '__main__':
    app.run(debug=True, port=5000)
