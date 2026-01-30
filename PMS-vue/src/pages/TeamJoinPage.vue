<template>
    <van-button type="round" @click="switchStatus()" id="btn">切换</van-button>
    <div>
        <van-button type="round" @click="doTeamAccept" id="btn">新的队伍</van-button>
        <div v-if="teamList.length>0">
            <van-card
            v-for="team in teamList"
            :thumb="teamPng"
            :desc="team.description"
            :title="`${team.name}`"
            >
                <template #bottom>
                    <div v-if="team.expireTime">
                        {{ '过期时间:'+formatDate(team.expireTime) }}
                    </div>
                </template>
                <template #footer>
                    <van-button  size="small" type="primary" plain @click="joinTeamChat(team.id)">入队聊天</van-button>
                    <van-button size="small" type="primary" plain @click="doQuit(team.id)">退出队伍</van-button>
                </template>
            </van-card>
        </div>
        <van-empty v-if="teamList.length<0 || !teamList" description="数据为空" />
    </div>
</template>

<script setup lang="ts">
  import { ref,onMounted } from 'vue';
    import { useRoute,useRouter } from 'vue-router';
    import myAxios from '../plugings/myAxios';
    import teamPng from '../assets/teamPng.png';

    const route = useRoute();
    const router = useRouter();
    const teamList = ref([]);
    const userId = ref();

    onMounted(async () => {
        const res = await myAxios.get('/team/list/join',{
            params: {
                searchText: ''
            }
        }).then((response) => {
            return response.data;
        }).catch((error) => {
            console.error('搜索出错:', error);
        });
        if(res){
            teamList.value = res;
        }
        const res2 = await myAxios.get('/user/current');
        if(res2.code === 200){
            userId.value = res2.data.id;
        } else {
            router.replace('/user/login');
        }
    });

    //切换按钮
    const switchStatus = () => {
        router.push('/friend')
    };
    //退出队伍
    const doQuit = async (id:number) => {
        const res = await myAxios.post('/team/quit', {
            teamId:id,
            userId:userId.value
        });
        if(res.code === 200){
            console.log('退出队伍成功');
            teamList.value = teamList.value.filter((team) => team.id !== id);
        }else{
            console.error('退出队伍失败:', res.message);
        }
    }

    const doTeamAccept = () => {
        router.push('/team/accept');
    }

    //进入聊天队伍
    const joinTeamChat = (id) =>{
        router.push({
            path: '/chat',
            query: { teamId: id } 
        });
    }

    //规范日期格式
    const formatDate = (d: string | number | Date) => {
        const date = new Date(d);
        if (isNaN(date.getTime())) return String(d ?? '');
        const y = date.getFullYear();
        const m = date.getMonth() + 1;
        const day = date.getDate();
        return `${y}-${m}-${day}`;
    }
  

</script>

<style> 
    #btn{
        width: 100%; 
        background-color: #2E85E2; 
        color:white;
        border: none; 
        margin-bottom: 2px;
    }
</style>