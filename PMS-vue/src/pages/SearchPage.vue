<template>
  <form action="/">
    <van-search
        v-model="searchText1"
        show-action
        placeholder="请输入搜索关键词"
        @cancel="onCalcel1"
    />
    </form>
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
    <van-search
        v-model="searchText2"
        show-action
        placeholder="请输入搜索标签的关键词"
        @cancel="onCancel2"
    />
    <van-tree-select
        v-model:active-id="activeIds"
        v-model:main-active-index="activeIndex"
        :items="tagList"
    />
    <van-button type="primary" block @click="doSearchResult">搜索</van-button>
</template>

<script setup lang="ts">
    import { ref,onMounted,watch } from 'vue';
    import { useRouter,useRoute } from 'vue-router';
    import myAxios from '../plugings/myAxios';

    const router = useRouter();
    const route = useRoute();
    const path = route.query.path;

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
    const searchText1 = ref('');
    const searchText2 = ref('');

    const onSearch = (value) => {
        const searchValue = value ?? searchText2.value;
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
    const onCancel1 = () => {
      searchText1.value = '';
    };
    const onCancel2 = () => {
      searchText2.value = '';
      tagList.value = originTagList.value;
    };
    
    const activeIds = ref([]);
    const activeIndex = ref(0);
    const doClose = (tag) => {
      activeIds.value = activeIds.value.filter(
        (id) => id !== tag
      );
    };

    const doSearchResult = () => {
      if(path==='index'){
        router.push({
          path: '/search/user',
          query: {
            tags: activeIds.value,
            searchText:searchText1.value
          },
        });
      }else if(path==='team'){
        router.push({
          path: '/search/team',
          query: {
            tags: activeIds.value,
            searchText:searchText1.value
          },
        });
      }
    };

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

    watch(
      searchText2, 
      (newVal) => {
        onSearch(newVal); 
      },
    );
</script>

<style>

</style>
