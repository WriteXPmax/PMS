<template>
     <div v-if="inviteTeamList.length>0">
        <van-card
          v-for="team in inviteTeamList"
          :desc="team.profit"
          :title="team.name"
          :thumb="teamPng"
        >
          <template #footer>
            <van-button size="small" type="primary" plain @click="agreeTeam(team.id)">同意</van-button>
            <van-button size="small" type="primary" plain @click="rejectTeam(team.id)">拒绝</van-button>
          </template>
        </van-card>
      </div>
      <van-empty v-if="inviteTeamList.length<0 || !inviteTeamList" description="数据为空" />
</template>

<script setup lang="ts">
  import { ref,onMounted } from 'vue';
  import { useRoute,useRouter } from 'vue-router';
  import myAxios from '../plugings/myAxios';
  import teamPng from '../assets/teamPng.png';

  const route = useRoute();
  const router = useRouter();
  //邀请的好友
  const inviteTeamList = ref([]);
  //获取自己的信息
  const currentUser = ref();
  const getCurrentUser = async () => {
    const res = await myAxios.get('/user/current');
    if(res.code === 200){
      currentUser.value = res.data;
    } else {
      console.error('获取用户信息失败:', res.message);
    }              
  };

  onMounted(async () => {
    const teamListData = await myAxios.get('/team/list/invite/wait', {
    }).then((response) => {
        return response.data;
    }).catch((error) => {
        console.error('搜索出错:', error);
    });

    if(teamListData){
      inviteTeamList.value = teamListData;
    }
    getCurrentUser();   
  });

  //同意按钮
  const agreeTeam = async (teamId:number) =>{
    const res = await myAxios.post('/team/accept', {
      userId:currentUser.value.id,
      teamId:teamId,
      status:1
    });
    if(res.code === 200){
      inviteTeamList.value = inviteTeamList.value.filter((team) => team.id !== teamId);
    }else{
      console.error('同意失败:', res.message);
    }  
  }
    
  //拒绝按钮
  const rejectTeam = async (teamId:number) =>{
      const res = await myAxios.post('/team/accept', {
      userId:currentUser.value.id,
      teamId:teamId,
      status:2
    });
    if(res.code === 200){
      inviteTeamList.value = inviteTeamList.value.filter((team) => team.id !== teamId);
    }else{
      console.error('拒绝失败:', res.message);
    }  
  }

</script>

<style>
  
</style>