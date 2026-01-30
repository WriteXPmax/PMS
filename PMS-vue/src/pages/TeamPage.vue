<template>
  <div id="teamPage">
    <van-button type="primary" @click="doUpdateTeam" style="width: 100%;">匹配队伍</van-button>
    <team-card-list :teamList="teamList"/>
    <van-empty v-if="teamList.length<0 || !teamList" description="数据为空" />
  </div>
</template>

<script setup lang="ts">
  import { useRouter } from 'vue-router';
  import TeamCardList from '../components/TeamCardList.vue';
  import { ref, onMounted } from 'vue';
  import myAxios from '../plugings/myAxios';

  const router = useRouter();
  const num = ref(0);

  const doJoinTeam = () => {
    router.push('/team/add');
  }

  const teamList = ref([]);

  const listTeam = async (val) => {
    const res = await myAxios.get('/team/match',{
      params: {
        num: num.value
      }
    });
    if(res.code === 200){
      teamList.value = res.data;
    }else{
      console.error('获取队伍列表失败:', res.message);
    }
  }
  onMounted( () => {
    listTeam();
  });

  const doUpdateTeam = () => {
    num.value = num.value + 1;
    listTeam();
  }

</script>

<style>

</style>