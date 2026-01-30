<template>
    <van-card
        v-for="user in userList"
        :desc="user.profit"
        :title="user.username"
        :thumb="user.avatarUrl"
    >
        <template #tags>
            <van-tag plain type="danger" v-for="tag in user.tags" style="margin-right: 8px; margin-top: 8px;">
                {{ tag }}
            </van-tag>
        </template>
        <template  #footer>
                <van-button size="small" type="primary" plain @click="openInvite(user.id)">邀请入队</van-button>
                <van-button size="small" type="primary" plain @click="addFriend(user.id)">添加好友</van-button>
            </template>
    </van-card>
    <invite-team
      :show="showJoinPopup"
      :user-id="inviteTargetUserId"
      @update:show="val => showJoinPopup = val"
      @confirm="doInviteConfirm"
    />
</template>

<script setup lang="ts">
    import { ref,onMounted } from 'vue';
    import { useRoute } from 'vue-router';
    import myAxios from '../plugings/myAxios';
    import InviteTeam from '../components/InviteTeam.vue';

    const route = useRoute();
    const userList = ref([]);
    const {tags} = route.query;
    const searchText = route.query.searchText;

    onMounted(async () => {
        const userListData = await myAxios.get('/user/search', {
            params: {
                searchText:searchText,
                tags: tags
            }
        }).then((response) => {
            console.log('搜索结果:', response);
            return response.data;
        }).catch((error) => {
            console.error('搜索出错:', error);
        });

        if(userListData){
            userListData.forEach(user => {
                if(user.tags){
                    user.tags = JSON.parse(user.tags);
                }
            });
            userList.value = userListData;
        }
    });

    const addFriend = async (friendId) => {
        const me = await myAxios.get('/user/current');
        
        const res = await myAxios.post('/friend/add', {
            userId:me.data.id,
            friendId:friendId
        })

        if(res.code === 200){
            console.log('发送成功');
        } else if(res.code === 20001){
            console.log('请勿重复邀请');
        } else {
            console.error('发送失败:', res.message);
        }
    };

    const showJoinPopup = ref(false);
    const inviteTargetUserId = ref<number|string|null>(null);
    const openInvite = (userId:number|string) => {
        inviteTargetUserId.value = userId;
        showJoinPopup.value = true;
    };
    const doInviteConfirm = async ({ teamId, userId }:{ teamId:number, userId:number|string|null }) => {
        try {
            const res = await myAxios.post('/team/invite', { userId: userId,teamId: teamId });
            if(res.code === 200){
                console.log('邀请已发送');
            } else if(res.code === 20002){
                console.log('请勿重复邀请');
            }else if(res.code === 20003){
                console.log('超过最大人数');
            } else {
                console.error('邀请失败:', res.message ?? '未知错误');
            }
        } catch (e:any) {
            console.error('邀请接口不可用或出错:', e);
        } finally {
            showJoinPopup.value = false;
        }
    };
</script>

<style>

</style>