<template>
    <van-search
        v-model="searchText"
        show-action
        placeholder="请输入搜索标签的关键词"
        @click="onSearch"
        @cancel="onCancel"
    />
    <van-divider content-position="left">已选标签</van-divider>
    <div v-if="activeIds.length === 0">请选择标签</div>
    <van-row gutter="16">
        <van-col v-for="tag in activeIds" :key="tag" style="padding-bottom: 16px;">
            <van-tag  closeable size="small" type="primary" @close="doClose(tag)">
                {{ tag }}
            </van-tag>
        </van-col>
    </van-row>
    <van-divider content-position="left">选择标签</van-divider>
    <van-tree-select
        v-model:active-id="activeIds"
        v-model:main-active-index="activeIndex"
        :items="tagList"
    />
    <van-button type="primary" block @click="showAddTagPopup = true" style="margin-bottom: 2px;">添加新标签</van-button>
    <van-button type="primary" block @click="updateTags">确认修改</van-button>
    
    <van-popup v-model:show="showAddTagPopup" position="center" round>
      <div class="pwd-popup">
        <van-field v-model="newTag" type="text" placeholder="请输入新标签" />
        <div style="display:flex; gap:8px; margin-top:12px;">
          <van-button block plain type="primary" @click="closeAddTagPopup">取消</van-button>
          <van-button block type="primary" :disabled="!newTag" @click="confirmAddTag">确认添加</van-button>
        </div>
      </div>
    </van-popup>
</template>

<script setup lang="ts">
    import { ref,onMounted } from 'vue';
    import { useRouter,useRoute } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const route = useRoute();
    
    const originTagList =  ref<any[]>([]);

    const convertFlatTagToTree = (flatTagList:any[]) => {
      const groupMap:any = flatTagList.reduce((map:any, tag:any) => {
        const typeName = tag.typeName;
        if (!map[typeName]) {
          map[typeName] = [];
        }
        map[typeName].push({
          text: tag.tagName,
          id: tag.tagName 
        });
        return map;
      }, {});
      return Object.entries(groupMap).map(([typeName, children]:any) => ({
        text: typeName,
        children
      }));
    };

    const tagList = ref<any[]>([]);
    const activeIndex = ref(0);
    const searchText = ref('');

    const onSearch = (value?:string) => {
        const searchValue = value ?? searchText.value;
        if (!searchValue) {
          tagList.value = originTagList.value;
          return;
        }
        tagList.value = originTagList.value.map((parentTag:any) => {
          const tempChildren = [...parentTag.children];
          const tempParentTag:any = { ...parentTag };
          tempParentTag.children = tempChildren.filter(item => item.text.includes(searchValue));
          return tempParentTag;
        });
    };

    const onCancel = () => {
      searchText.value = '';
      tagList.value = originTagList.value;
    };

    const activeIds = ref<string[]>([]);
    const teamId = route.query.id as any;
    try {
      const initialTags = route.query.tags as any;
      activeIds.value = Array.isArray(initialTags) ? initialTags : JSON.parse(initialTags as string);
    } catch {
      activeIds.value = [];
    }
    const doClose = (tag:string) => {
      activeIds.value = activeIds.value.filter(
        (id) => id !== tag
      );
    };

    const showAddTagPopup = ref(false);
    const newTag = ref('');
    const closeAddTagPopup = () => {
      showAddTagPopup.value = false;
      newTag.value = '';
    }
    
    const confirmAddTag = async () => {
      const res = await myAxios.post('/user/add/tag', {
          tagName: newTag.value
      })
      if(res.code === 200){
          if (!activeIds.value.includes(newTag.value)) {
            activeIds.value.push(newTag.value);
          }
          const existGroup:any = originTagList.value.find((g:any) => g.text === '其他');
          if (existGroup) {
            const existChild = existGroup.children?.find((c:any) => c.id === newTag.value);
            if (!existChild) {
              existGroup.children = [...(existGroup.children || []), { text: newTag.value, id: newTag.value }];
            }
          } else {
            originTagList.value = [...originTagList.value, {
              text: '其他',
              children: [{ text: newTag.value, id: newTag.value }]
            }];
          }
          tagList.value = originTagList.value;
          closeAddTagPopup();
      } else {
          console.error('修改失败:', res.message);
      }
    }

    const updateTags = async () => {
      const tagsStr = JSON.stringify(activeIds.value);
      const from = route.query.from as string;
      if (from === 'add') {
        router.replace({
          path: '/team/add',
          query: {
            tags: tagsStr
          }
        });
      } else {
        router.replace({
          path: '/team/update',
          query: {
            id: teamId,
            tags: tagsStr
          }
        });
      }
    }

    onMounted(async () => {
      const tagListData = await myAxios.get('/tag/list')
      .then((response) => {
            return response.data;
      }).catch((error) => {
            console.error('搜索出错:', error);
      });
      originTagList.value = convertFlatTagToTree(tagListData || []);
      tagList.value = originTagList.value;
    });
</script>

<style>

</style>
