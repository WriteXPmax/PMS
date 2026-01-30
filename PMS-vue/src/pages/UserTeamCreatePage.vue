<template>
  <div id="teamPage">
    <van-search v-model="searchText" placeholder="搜索队伍" @search="doSearch(searchText)"/>
    <van-button type="primary" @click="doJoinTeam" style="width: 100%;">创建队伍</van-button>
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

  const doJoinTeam = () => {
    router.push('/team/add');
  }

  const teamList = ref([]);

  const listTeam = async (val) => {
    console.log('搜索队伍:', val);
    const res = await myAxios.get('/team/list/create',{
      params: {
        searchText: val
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

  const doSearch = (val) => {
    listTeam(val);
  }
</script>

<style>

</style>