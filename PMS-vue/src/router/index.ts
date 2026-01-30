import { createRouter, createWebHistory } from 'vue-router';
import Login from '../pages/Login.vue';
import Register from '../pages/Register.vue';
import Index from '../pages/Index.vue';
import Team from '../pages/TeamPage.vue';
import User from '../pages/UserPage.vue';
import Search from '../pages/SearchPage.vue';
import SearchUserResult from '../pages/SearchUserResultPage.vue';
import SearchTeamResult from '../pages/SearchTeamResultPage.vue';
import UserEdit from '../pages/UserEditPage.vue';
import UserEditTags from '../pages/UserEditTagsPage.vue';
import UserEditAvatar from '../pages/UserEditAvatarPage.vue';
import TeamAddPage from '../pages/TeamAddPage.vue';
import TeamUpdate from '../pages/TeamUpdatePage.vue';
import TeamAccept from '../pages/TeamAcceptPage.vue';
import TeamEditTags from '../pages/TeamEditTagsPage.vue';
import TeamJoinPage from '../pages/TeamJoinPage.vue';
import UserUpdatePage from '../pages/UserUpdatePage.vue';
import UserTeamCreate from '../pages/UserTeamCreatePage.vue';
import ChatRoom from '../pages/ChatRoom.vue';
import Friend from '../pages/FriendPage.vue';
import FriendAccept from '../pages/FriendAcceptPage.vue';
import DataAnalysis from '../pages/DataAnalysisPage.vue';
import TagsUpdate from '../pages/TagsUpdatePage.vue';


const routes = [
    {path: '/', component: Login },
    {path: '/register', component: Register },
    {path: '/index', component: Index },
    {path: '/user', component: User },
    {path: '/user/edit', component: UserEdit },
    {path: '/user/edit/tags', component:UserEditTags},
    {path: '/user/edit/avatar', component: UserEditAvatar },
    {path: '/user/update', component: UserUpdatePage },
    {path: '/user/team/create', component: UserTeamCreate },
    {path: '/team', component: Team },
    {path: '/team/join', component: TeamJoinPage},
    {path: '/team/add', component: TeamAddPage },
    {path: '/team/update', component: TeamUpdate },
    {path: '/team/edit/tags', component: TeamEditTags},
    {path: '/team/accept', component: TeamAccept},
    {path: '/friend', component: Friend },
    {path: '/friend/accept', component:FriendAccept},
    {path: '/search', component: Search },
    {path: '/search/user', component: SearchUserResult },
    {path: '/search/team', component:SearchTeamResult},
    {path: '/chat', component: ChatRoom },
    {path: '/data/analysis', component:DataAnalysis},
    {path: '/tags/update', component:TagsUpdate}

]
const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
