<template>
    <team-card-list :teamList="teamList"/>
</template>

<script setup lang="ts">
    import { ref,onMounted } from 'vue';
    import { useRoute } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const route = useRoute();
    const teamList = ref([]);
    const {tags} = route.query;
    const searchText = route.query.searchText;

    onMounted(async () => {
        const teamListData = await myAxios.get('/team/search', {
            params: {
                searchText:searchText,
                tags: tags
            },
        }).then((response) => {
            console.log('搜索结果:', response);
            return response.data;
        }).catch((error) => {
            console.error('搜索出错:', error);
        });

        if(teamListData){
            teamList.value = teamListData;
        }
    });

</script>

<style>

</style>