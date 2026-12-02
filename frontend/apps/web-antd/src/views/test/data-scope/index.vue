<script lang="ts" setup>
/**
 * 数据权限测试页面
 * 用于演示和测试不同数据权限范围的效果
 *
 * @author CX
 * @since 2026-01-16
 */
import { ref, reactive, onMounted, h, computed } from 'vue';
import {
  Card,
  Form,
  FormItem,
  Input,
  Button,
  Space,
  Table,
  Tag,
  Popconfirm,
  Modal,
  Alert,
  Descriptions,
  DescriptionsItem,
  message,
  Textarea,
} from 'ant-design-vue';
import {
  PlusOutlined,
  SearchOutlined,
  ReloadOutlined,
  EditOutlined,
  DeleteOutlined,
  InfoCircleOutlined,
} from '@ant-design/icons-vue';
import type { TableColumnsType, TablePaginationConfig } from 'ant-design-vue';
import {
  getTestDataScopeList,
  createTestDataScope,
  updateTestDataScope,
  deleteTestDataScope,
  type TestDataScopeRecord,
  type TestDataScopeQueryParams,
  type TestDataScopeDTO,
  type DataScopeInfo,
} from '#/api/test/dataScope';
import { $t } from '#/locales';

defineOptions({ name: 'DataScopeTest' });

// ============ 数据权限信息 ============

/** 当前用户数据权限信息 */
const dataScopeInfo = ref<DataScopeInfo | null>(null);

/** 数据权限类型对应的标签颜色 */
const dataScopeColors: Record<number, string> = {
  1: 'green',    // 全部数据
  2: 'blue',     // 本部门
  3: 'cyan',     // 本部门及下级
  4: 'orange',   // 仅本人
  5: 'purple',   // 自定义部门
};

/** 数据权限类型名称 */
const dataScopeLabels: Record<number, string> = {
  1: $t('page.test.dataScope.scope1Label'),
  2: $t('page.test.dataScope.scope2Label'),
  3: $t('page.test.dataScope.scope3Label'),
  4: $t('page.test.dataScope.scope4Label'),
  5: $t('page.test.dataScope.scope5Label'),
};

/** 数据权限类型描述 */
const dataScopeDescriptions: Record<number, string> = {
  1: $t('page.test.dataScope.scope1Desc'),
  2: $t('page.test.dataScope.scope2Desc'),
  3: $t('page.test.dataScope.scope3Desc'),
  4: $t('page.test.dataScope.scope4Desc'),
  5: $t('page.test.dataScope.scope5Desc'),
};

// ============ 搜索相关 ============

/** 搜索表单数据 */
const searchForm = reactive<TestDataScopeQueryParams>({
  title: '',
});

/** 重置搜索表单 */
function handleResetSearch() {
  searchForm.title = '';
  handleSearch();
}

/** 执行搜索 */
function handleSearch() {
  pagination.current = 1;
  loadData();
}

// ============ 表格相关 ============

/** 加载状态 */
const loading = ref(false);

/** 表格数据 */
const dataSource = ref<TestDataScopeRecord[]>([]);

/** 分页配置 */
const pagination = reactive<TablePaginationConfig>({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total: number) => $t('page.sys.common.total', { total }),
});

/** 表格列配置 */
const columns: TableColumnsType = [
  { title: 'ID', dataIndex: 'id', width: 80 },
  { title: $t('page.test.dataScope.dataTitle'), dataIndex: 'title', width: 200 },
  { title: $t('page.test.dataScope.content'), dataIndex: 'content', width: 250, ellipsis: true },
  {
    title: $t('page.test.dataScope.dept'),
    dataIndex: 'deptName',
    width: 120,
    customRender: ({ text, record }) => {
      return h(
        Tag,
        { color: 'blue' },
        () =>
          text ||
          $t('page.test.dataScope.deptIdLabel', { id: record.deptId }),
      );
    },
  },
  {
    title: $t('page.test.dataScope.creator'),
    dataIndex: 'createByName',
    width: 100,
    customRender: ({ text, record }) => {
      return h(
        Tag,
        { color: 'green' },
        () =>
          text ||
          $t('page.test.dataScope.userIdLabel', { id: record.createBy }),
      );
    },
  },
  { title: $t('page.sys.common.createdAt'), dataIndex: 'createTime', width: 180 },
  {
    title: $t('page.sys.common.operation'),
    key: 'action',
    width: 150,
    fixed: 'right',
  },
];

/** 加载表格数据 */
async function loadData() {
  loading.value = true;
  try {
    const params: TestDataScopeQueryParams = {
      page: pagination.current,
      size: pagination.pageSize,
      ...searchForm,
    };
    const result = await getTestDataScopeList(params);
    dataSource.value = result.content;
    pagination.total = result.total;
    dataScopeInfo.value = result.dataScope;
  } catch (error: any) {
    message.error(error.message || $t('page.test.dataScope.loadFailed'));
  } finally {
    loading.value = false;
  }
}

/** 表格分页变化 */
function handleTableChange(pag: TablePaginationConfig) {
  pagination.current = pag.current || 1;
  pagination.pageSize = pag.pageSize || 10;
  loadData();
}

// ============ 新增/编辑弹窗 ============

/** 弹窗可见性 */
const modalVisible = ref(false);

/** 弹窗标题 */
const modalTitle = computed(() =>
  editingId.value
    ? $t('page.test.dataScope.editTitle')
    : $t('page.test.dataScope.addTitle'),
);

/** 编辑中的ID */
const editingId = ref<number | null>(null);

/** 表单数据 */
const formData = reactive<TestDataScopeDTO>({
  title: '',
  content: '',
});

/** 表单提交中 */
const submitting = ref(false);

/** 打开新增弹窗 */
function handleAdd() {
  editingId.value = null;
  formData.title = '';
  formData.content = '';
  modalVisible.value = true;
}

/** 打开编辑弹窗 */
function handleEdit(record: TestDataScopeRecord) {
  editingId.value = record.id;
  formData.title = record.title;
  formData.content = record.content || '';
  modalVisible.value = true;
}

/** 提交表单 */
async function handleSubmit() {
  if (!formData.title.trim()) {
    message.warning($t('page.test.dataScope.pleaseInputTitle'));
    return;
  }

  submitting.value = true;
  try {
    if (editingId.value) {
      await updateTestDataScope(editingId.value, formData);
      message.success($t('page.test.dataScope.updated'));
    } else {
      await createTestDataScope(formData);
      message.success($t('page.test.dataScope.created'));
    }
    modalVisible.value = false;
    loadData();
  } catch (error: any) {
    message.error(error.message || $t('page.test.dataScope.operationFailed'));
  } finally {
    submitting.value = false;
  }
}

/** 删除数据 */
async function handleDelete(record: TestDataScopeRecord) {
  try {
    await deleteTestDataScope(record.id);
    message.success($t('page.sys.common.deleteSuccess'));
    loadData();
  } catch (error: any) {
    message.error(error.message || $t('page.test.dataScope.deleteFailed'));
  }
}

// ============ 初始化 ============

onMounted(() => {
  loadData();
});
</script>

<template>
  <div class="p-4">
    <!-- 数据权限信息展示 -->
    <Card
      class="mb-4"
      :title="$t('page.test.dataScope.currentUserScope')"
      :bordered="false"
    >
      <template #extra>
        <InfoCircleOutlined class="text-blue-500" />
      </template>
      <Alert
        v-if="dataScopeInfo"
        :type="dataScopeInfo.type === 1 ? 'success' : 'info'"
        show-icon
        class="mb-4"
      >
        <template #message>
          <span class="font-bold">{{ dataScopeLabels[dataScopeInfo.type] }}</span>
        </template>
        <template #description>
          {{ dataScopeDescriptions[dataScopeInfo.type] }}
        </template>
      </Alert>

      <Descriptions v-if="dataScopeInfo" :column="4" bordered size="small">
        <DescriptionsItem :label="$t('page.test.dataScope.permissionType')">
          <Tag :color="dataScopeColors[dataScopeInfo.type]">
            {{ dataScopeLabels[dataScopeInfo.type] }}
          </Tag>
        </DescriptionsItem>
        <DescriptionsItem :label="$t('page.test.dataScope.userId')">
          {{ dataScopeInfo.userId }}
        </DescriptionsItem>
        <DescriptionsItem :label="$t('page.test.dataScope.deptId')">
          {{ dataScopeInfo.deptId || $t('page.test.dataScope.none') }}
        </DescriptionsItem>
        <DescriptionsItem :label="$t('page.test.dataScope.customDept')">
          <template v-if="dataScopeInfo.customDeptIds?.length">
            <Tag v-for="id in dataScopeInfo.customDeptIds" :key="id" color="purple">
              {{ id }}
            </Tag>
          </template>
          <span v-else class="text-gray-400">{{ $t('page.test.dataScope.none') }}</span>
        </DescriptionsItem>
      </Descriptions>
    </Card>

    <!-- 搜索和操作 -->
    <Card class="mb-4" :bordered="false">
      <Form layout="inline" class="mb-4">
        <FormItem :label="$t('page.test.dataScope.dataTitle')">
          <Input
            v-model:value="searchForm.title"
            :placeholder="$t('page.test.dataScope.titleKeywordPlaceholder')"
            allow-clear
            style="width: 200px"
            @press-enter="handleSearch"
          />
        </FormItem>
        <FormItem>
          <Space>
            <Button type="primary" @click="handleSearch">
              <template #icon><SearchOutlined /></template>
              {{ $t('page.test.dataScope.search') }}
            </Button>
            <Button @click="handleResetSearch">
              <template #icon><ReloadOutlined /></template>
              {{ $t('page.test.dataScope.reset') }}
            </Button>
            <Button
              v-access:code="'test:dataScope:add'"
              type="primary"
              @click="handleAdd"
            >
              <template #icon><PlusOutlined /></template>
              {{ $t('page.test.dataScope.add') }}
            </Button>
          </Space>
        </FormItem>
      </Form>

      <!-- 数据表格 -->
      <Table
        :columns="columns"
        :data-source="dataSource"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        :scroll="{ x: 1100 }"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <Space>
              <Button
                v-access:code="'test:dataScope:edit'"
                type="link"
                size="small"
                @click="handleEdit(record)"
              >
                <template #icon><EditOutlined /></template>
                {{ $t('page.test.dataScope.edit') }}
              </Button>
              <Popconfirm
                :title="$t('page.test.dataScope.deleteConfirm')"
                :ok-text="$t('page.test.dataScope.confirm')"
                :cancel-text="$t('page.test.dataScope.cancel')"
                @confirm="handleDelete(record)"
              >
                <Button
                  v-access:code="'test:dataScope:delete'"
                  type="link"
                  danger
                  size="small"
                >
                  <template #icon><DeleteOutlined /></template>
                  {{ $t('page.test.dataScope.delete') }}
                </Button>
              </Popconfirm>
            </Space>
          </template>
        </template>
      </Table>
    </Card>

    <!-- 新增/编辑弹窗 -->
    <Modal
      v-model:open="modalVisible"
      :title="modalTitle"
      :confirm-loading="submitting"
      @ok="handleSubmit"
    >
      <Form layout="vertical" class="mt-4">
        <FormItem :label="$t('page.test.dataScope.dataTitle')" required>
          <Input
            v-model:value="formData.title"
            :placeholder="$t('page.test.dataScope.pleaseInputTitle')"
            :maxlength="100"
            show-count
          />
        </FormItem>
        <FormItem :label="$t('page.test.dataScope.content')">
          <Textarea
            v-model:value="formData.content"
            :placeholder="$t('page.test.dataScope.pleaseInputContent')"
            :rows="4"
            :maxlength="500"
            show-count
          />
        </FormItem>
      </Form>
    </Modal>

    <!-- 测试说明 -->
    <Card :title="$t('page.test.dataScope.noteTitle')" :bordered="false">
      <Alert type="warning" show-icon class="mb-4">
        <template #message>{{ $t('page.test.dataScope.testAccountInfo') }}</template>
        <template #description>
          <div class="mt-2">
            <p><strong>{{ $t('page.test.dataScope.testPassword') }}</strong></p>
            <ul class="list-disc list-inside mt-2 space-y-1">
              <li>{{ $t('page.test.dataScope.testAccount1') }}</li>
              <li>{{ $t('page.test.dataScope.testAccount2') }}</li>
              <li>{{ $t('page.test.dataScope.testAccount3') }}</li>
              <li>{{ $t('page.test.dataScope.testAccount4') }}</li>
              <li>{{ $t('page.test.dataScope.testAccount5') }}</li>
            </ul>
          </div>
        </template>
      </Alert>

      <Descriptions bordered size="small" :column="1">
        <DescriptionsItem :label="$t('page.test.dataScope.testSteps')">
          <ol class="list-decimal list-inside space-y-1">
            <li>{{ $t('page.test.dataScope.step1') }}</li>
            <li>{{ $t('page.test.dataScope.step2') }}</li>
            <li>{{ $t('page.test.dataScope.step3') }}</li>
            <li>{{ $t('page.test.dataScope.step4') }}</li>
            <li>{{ $t('page.test.dataScope.step5') }}</li>
          </ol>
        </DescriptionsItem>
      </Descriptions>
    </Card>
  </div>
</template>
