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
        <van-col v-for="tag in activeIds" style="padding-bottom: 16px;">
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
    import { ref,onMounted ,watch } from 'vue';
    import { useRouter,useRoute } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const route = useRoute();
    
    const originTagList =  ref([]);

    //将传来的标签信息匹配前端的展示页面
    const convertFlatTagToTree = (flatTagList) => {
      // 1. 第一步：按 typeName 分组（构建 分组名: 标签数组 的映射）
      const groupMap = flatTagList.reduce((map, tag) => {
        const typeName = tag.typeName; // 分组名称,按照种类分组
        // 若该分组尚未存在，初始化一个空数组
        if (!map[typeName]) {
          map[typeName] = [];
        }
        // 向该分组中添加标签
        map[typeName].push({
          text: tag.tagName,
          id: tag.tagName 
        });
        return map;
      }, {});

      // 2. 第二步：将分组对象转换为目标数组格式
      return Object.entries(groupMap).map(([typeName, children]) => ({
        text: typeName, // 分组名称
        children: children // 该分组下的所有标签
      }));
    };

    const tagList = ref([]);
    const activeIndex = ref(0);
    const searchText = ref('');

    const onSearch = (value) => {
        const searchValue = value ?? searchText.value;
        if (!searchValue) {
          tagList.value = originTagList.value;
          return;
        }
        tagList.value = originTagList.value.map(parentTag => {
          const tempChildren = [...parentTag.children];
          const tempParentTag = { ...parentTag };
          tempParentTag.children = tempChildren.filter(item => item.text.includes(searchValue));
          return tempParentTag;
        });
    };

    //取消按钮
    const onCancel = () => {
      searchText.value = '';
      tagList.value = originTagList.value;
    };

    //标签
    const activeIds = ref([]);
    const userId = route.query.id;
    activeIds.value = JSON.parse(route.query.tags);
    const doClose = (tag) => {
      activeIds.value = activeIds.value.filter(
        (id) => id !== tag
      );
    };

    //添加新标签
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
          const existGroup = originTagList.value.find((g:any) => g.text === '其他');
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

    //更新用户标签
    const updateTags = async () => {
      const res = await myAxios.post('/user/update/tags', {
          id: userId,
          tags: JSON.stringify(activeIds.value)
      })
      if(res.code === 200){
          console.log('修改成功');
          router.back();
      } else {
          console.error('修改失败:', res.message);
      }
    }

    onMounted(async () => {
      const tagListData = await myAxios.get('/tag/list')
      .then((response) => {
            return response.data;
      }).catch((error) => {
            console.error('搜索出错:', error);
      });
      originTagList.value = convertFlatTagToTree(tagListData);
      tagList.value = originTagList.value;
    });

   
</script>

<style>

</style>
