<template>
  <van-button type="round" block @click="onAddType" id="btn">添加种类</van-button>
  <van-button type="round" block @click="onAddTag" id="btn">添加新标签</van-button>
  <van-collapse v-model="activeNames">
    <van-collapse-item
      v-for="type in types"
      :key="type.id"
      :name="String(type.id)"
    >
      <template #title>
        <div class="collapse-title">
          <span>{{ type.typeName }}</span>
          <div style="margin-right: 30px;">
            <van-button size="small" type="primary" @click.stop="onUpdateType(type)" style="margin-right: 10px;">更新</van-button>
            <van-button size="small" type="danger" @click="onDeleteType(type)">删除</van-button>
          </div>
        </div>
      </template>
      <div class="tag-list">
        <div class="tag-row" v-for="tag in getTagsByTypeId(type.id)" :key="tag.id">
          <span class="tag-name">{{ tag.tagName }}</span>
          <div class="tag-actions">
            <van-button size="small" type="primary" @click="onUpdateTag(tag)">更新</van-button>
            <van-button size="small" type="danger" @click="onDeleteTag(tag)">删除</van-button>
          </div>
        </div>
        <div v-if="getTagsByTypeId(type.id).length === 0" class="empty-tip">暂无标签</div>
      </div>
    </van-collapse-item>
  </van-collapse>
  <div v-if="confirmVisible" class="modal-mask">
    <div class="modal-dialog">
      <div class="modal-title">{{ confirmTitle }}</div>
      <div class="modal-message">{{ confirmMessage }}</div>
      <div class="modal-actions">
        <button class="btn cancel" @click="handleConfirmCancel">取消</button>
        <button class="btn ok" @click="handleConfirmOk">确定</button>
      </div>
    </div>
  </div>
  <van-popup v-model:show="inputDialogVisible" position="center">
    <div class="input-dialog">
      <div class="title">{{ inputDialogTitle }}</div>
      <van-field v-model="inputDialogValue" label="名称" placeholder="请输入名称" />
      <van-field v-if="inputDialogMode === 'addTag'" label="选择种类">
        <template #input>
          <van-radio-group v-model="inputDialogSelectedTypeId" direction="vertical">
            <van-radio v-for="type in types" :key="type.id" :name="type.id">{{ type.typeName }}</van-radio>
          </van-radio-group>
        </template>
      </van-field>
      <div class="actions">
        <van-button @click="inputDialogVisible = false">取消</van-button>
        <van-button type="primary" @click="handleInputConfirm">确定</van-button>
      </div>
    </div>
  </van-popup>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import myAxios from '../plugings/myAxios'

  interface TypeItem {
    id: number
    typeName: string
    isDelete?: number
  }
  interface TagItem {
    id: number
    tagName: string
    typeId: number
    typeName?: string
  }

  const activeNames = ref<string[]>([])
  const types = ref<TypeItem[]>([])
  const tags = ref<TagItem[]>([])
  const tagsByType = ref<Record<string, TagItem[]>>({})
  const confirmVisible = ref(false)
  const confirmTitle = ref('确认删除')
  const confirmMessage = ref('')
  let confirmAction: (() => void | Promise<void>) | null = null
  const inputDialogVisible = ref(false)
  const inputDialogTitle = ref('')
  const inputDialogMode = ref('')
  const inputDialogValue = ref('')
  const inputDialogSelectedTypeId = ref<number | null>(null)
  let inputDialogOnConfirm: (() => void | Promise<void>) | null = null

  // 打开确认弹窗
  const openConfirm = (message: string, action: () => void | Promise<void>) => {
    confirmTitle.value = '确认删除'
    confirmMessage.value = message
    confirmAction = action
    confirmVisible.value = true
  }
  // 取消确认弹窗
  const handleConfirmCancel = () => {
    confirmVisible.value = false
    confirmMessage.value = ''
    confirmAction = null
  }
  // 确认弹窗确定
  const handleConfirmOk = async () => {
    if (confirmAction) {
      await confirmAction()
    }
    handleConfirmCancel()
  }

  // 确认输入弹窗
  const handleInputConfirm = async () => {
    if (inputDialogOnConfirm) {
      await inputDialogOnConfirm()
    }
    inputDialogVisible.value = false
    inputDialogValue.value = ''
    inputDialogSelectedTypeId.value = null
    inputDialogOnConfirm = null
  }

  // 根据种类ID获取标签
  const getTagsByTypeId = (typeId: number) => {
    const key = String(typeId)
    return tagsByType.value[key] || []
  }

  // 分组标签
  const groupTags = () => {
    const grouped: Record<string, TagItem[]> = {}
    for (const tag of tags.value) {
      const key = String(tag.typeId)
      if (!grouped[key]) grouped[key] = []
      grouped[key].push(tag)
    }
    tagsByType.value = grouped
  }

  // 加载种类
  const fetchTypes = async () => {
    const res = await myAxios.get('/type/list')
    if (res.code === 200 && Array.isArray(res.data)) {
      types.value = res.data
      activeNames.value = []
    }
  }

  // 加载标签
  const fetchTags = async () => {
    const res = await myAxios.get('/tag/list')
    if (res.code === 200 && Array.isArray(res.data)) {
      tags.value = res.data
      groupTags()
    }
  }

  // 更新标签
  const onUpdateTag = (tag: TagItem) => {
    inputDialogTitle.value = '更新标签'
    inputDialogMode.value = 'updateTag'
    inputDialogValue.value = tag.tagName
    inputDialogOnConfirm = async () => {
      const name = inputDialogValue.value.trim()
      if (!name || name === tag.tagName) return
      const res = await myAxios.post('/tag/update', { id: tag.id, tagName: name })
      if (res.code === 200) {
        const t = tags.value.find((x) => x.id === tag.id)
        if (t) t.tagName = name
        groupTags()
      }
    }
    inputDialogVisible.value = true
  }

  // 删除标签
  const onDeleteTag = async (tag: TagItem) => {
    openConfirm(`确认删除标签「${tag.tagName}」？`, async () => {
      const res = await myAxios.post('/tag/delete', new URLSearchParams({ id: String(tag.id) }))
      if (res.code === 200) {
        tags.value = tags.value.filter((x) => x.id !== tag.id)
        groupTags()
      }
    })
  }

  // 更新种类
  const onUpdateType = (type: TypeItem) => {
    inputDialogTitle.value = '更新种类'
    inputDialogMode.value = 'updateType'
    inputDialogValue.value = type.typeName
    inputDialogOnConfirm = async () => {
      const name = inputDialogValue.value.trim()
      if (!name || name === type.typeName) return
      const res = await myAxios.post('/type/update', { id: type.id, typeName: name })
      if (res.code === 200) {
        const item = types.value.find((x) => x.id === type.id)
        if (item) item.typeName = name
      }
    }
    inputDialogVisible.value = true
  }

  // 添加种类
  const onAddType = () => {
    inputDialogTitle.value = '添加种类'
    inputDialogMode.value = 'addType'
    inputDialogValue.value = ''
    inputDialogOnConfirm = async () => {
      const name = inputDialogValue.value.trim()
      if (!name) return
      const res = await myAxios.post('/type/add', { typeName: name })
      if (res.code === 200) {
        await fetchTypes()
      }
    }
    inputDialogVisible.value = true
  }

  // 添加标签
  const onAddTag = () => {
    inputDialogTitle.value = '添加标签'
    inputDialogMode.value = 'addTag'
    inputDialogValue.value = ''
    inputDialogSelectedTypeId.value = types.value.length > 0 ? types.value[0].id : null
    inputDialogOnConfirm = async () => {
      const name = inputDialogValue.value.trim()
      const typeId = inputDialogSelectedTypeId.value
      if (!name || !typeId) return
      const res = await myAxios.post('/tag/add', { tagName: name, typeId })
      if (res.code === 200) {
        await fetchTags()
      }
    }
    inputDialogVisible.value = true
  }

  // 删除种类
  const onDeleteType = async (type: TypeItem) => {
    openConfirm(`确认删除种类「${type.typeName}」？`, async () => {
      const res = await myAxios.post('/type/delete', new URLSearchParams({ id: String(type.id)}))
      if (res.code === 200) {
        types.value = types.value.filter((x) => x.id !== type.id)
        // 同步移除该类型的标签
        tags.value = tags.value.filter((t) => t.typeId !== type.id)
        groupTags()
      }
    })
  }

  onMounted(async () => {
    await fetchTypes()
    await fetchTags()
  })
</script>

<style scoped>
  .tag-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  .tag-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px solid #f2f2f2;
  }
  .tag-name {
    font-size: 14px;
    color: #333;
  }
  .tag-actions {
    display: flex;
    gap: 8px;
  }
  .empty-tip {
    padding: 8px 0;
    color: #999;
    font-size: 12px;
  }
  .collapse-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }
  #btn{
        width: 100%; 
        background-color: #2E85E2; 
        color:white;
        border: none; 
        margin-bottom: 2px;
    }
  .modal-mask {
    position: fixed;
    left: 0; right: 0; top: 0; bottom: 0;
    background: rgba(0,0,0,0.45);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2000;
  }
  .modal-dialog {
    width: 80%;
    max-width: 360px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 8px 24px rgba(0,0,0,0.2);
    padding: 16px;
  }
  .modal-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 8px;
  }
  .modal-message {
    font-size: 14px;
    color: #555;
    margin-bottom: 16px;
  }
  .modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }
  .modal-actions .btn {
    padding: 8px 12px;
    border-radius: 4px;
    border: 1px solid #ddd;
    cursor: pointer;
    background: #fff;
  }
  .modal-actions .btn.ok {
    background: #e53e3e;
    color: #fff;
    border-color: #e53e3e;
  }
  .modal-actions .btn.cancel {
    background: #f3f4f6;
  }
  .input-dialog {
    width: 300px;
    padding: 16px;
    background: #fff;
    border-radius: 8px;
  }
  .input-dialog .title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
  }
  .input-dialog .actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 16px;
  }
</style>
