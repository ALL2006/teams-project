<template>
  <div class="profile-container">
    <a-card title="个人中心" :bordered="false">
      <a-row :gutter="24">
        <a-col :span="8">
          <a-card title="个人信息" :bordered="false">
            <div class="user-info">
              <a-avatar :size="100" :src="userInfo.avatar">
                {{ userInfo.realName?.charAt(0) || 'U' }}
              </a-avatar>
              <h2>{{ userInfo.realName || '用户' }}</h2>
              <p>{{ userInfo.email }}</p>
              <a-tag color="blue" v-for="role in userInfo.roles" :key="role">{{ role }}</a-tag>
            </div>
          </a-card>
        </a-col>
        <a-col :span="16">
          <a-card title="基本资料" :bordered="false">
            <a-descriptions :column="2" bordered>
              <a-descriptions-item label="用户名">{{ userInfo.username }}</a-descriptions-item>
              <a-descriptions-item label="邮箱">{{ userInfo.email }}</a-descriptions-item>
              <a-descriptions-item label="真实姓名">{{ userInfo.realName }}</a-descriptions-item>
              <a-descriptions-item label="手机号">{{ userInfo.phone }}</a-descriptions-item>
              <a-descriptions-item label="部门">{{ userInfo.department }}</a-descriptions-item>
              <a-descriptions-item label="职位">{{ userInfo.position }}</a-descriptions-item>
              <a-descriptions-item label="注册时间" :span="2">
                {{ userInfo.createdAt }}
              </a-descriptions-item>
            </a-descriptions>
            <div class="actions" style="margin-top: 16px">
              <a-button type="primary" @click="showEditModal">编辑资料</a-button>
            </div>
          </a-card>

          <a-card title="安全设置" style="margin-top: 16px">
            <a-list :data-source="securityItems" size="small">
              <template #renderItem="{ item }">
                <a-list-item>
                  <a-list-item-meta :title="item.title" :description="item.description" />
                  <template #actions>
                    <a-button type="link" size="small" @click="item.action">
                      {{ item.button }}
                    </a-button>
                  </template>
                </a-list-item>
              </template>
            </a-list>
          </a-card>
        </a-col>
      </a-row>
    </a-card>

    <!-- 编辑资料弹窗 -->
    <a-modal
      v-model:open="editModalVisible"
      title="编辑资料"
      @ok="handleEditOk"
      :confirm-loading="editLoading"
    >
      <a-form ref="formRef" :model="formState" :label-col="{ span: 6 }">
        <a-form-item label="真实姓名" name="realName">
          <a-input v-model:value="formState.realName" placeholder="请输入真实姓名" />
        </a-form-item>
        <a-form-item label="邮箱" name="email">
          <a-input v-model:value="formState.email" placeholder="请输入邮箱" />
        </a-form-item>
        <a-form-item label="手机号" name="phone">
          <a-input v-model:value="formState.phone" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="部门" name="department">
          <a-input v-model:value="formState.department" placeholder="请输入部门" />
        </a-form-item>
        <a-form-item label="职位" name="position">
          <a-input v-model:value="formState.position" placeholder="请输入职位" />
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 修改密码弹窗 -->
    <a-modal
      v-model:open="passwordModalVisible"
      title="修改密码"
      @ok="handlePasswordOk"
      :confirm-loading="passwordLoading"
    >
      <a-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" :label-col="{ span: 6 }">
        <a-form-item label="原密码" name="oldPassword">
          <a-input-password v-model:value="passwordForm.oldPassword" placeholder="请输入原密码" />
        </a-form-item>
        <a-form-item label="新密码" name="newPassword">
          <a-input-password v-model:value="passwordForm.newPassword" placeholder="请输入新密码" />
        </a-form-item>
        <a-form-item label="确认密码" name="confirmPassword">
          <a-input-password
            v-model:value="passwordForm.confirmPassword"
            placeholder="请再次输入新密码"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { message } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue'

const userStore = useUserStore()
const userInfo = ref<any>({
  username: 'admin',
  email: 'admin@example.com',
  realName: '管理员',
  phone: '13800138000',
  department: '技术部',
  position: '技术总监',
  roles: ['超级管理员'],
  createdAt: '2024-01-01 00:00:00'
})

// 编辑资料
const editModalVisible = ref(false)
const editLoading = ref(false)
const formRef = ref<FormInstance>()
const formState = reactive({
  realName: '',
  email: '',
  phone: '',
  department: '',
  position: ''
})

const showEditModal = () => {
  Object.assign(formState, {
    realName: userInfo.value.realName,
    email: userInfo.value.email,
    phone: userInfo.value.phone,
    department: userInfo.value.department,
    position: userInfo.value.position
  })
  editModalVisible.value = true
}

const handleEditOk = async () => {
  try {
    editLoading.value = true
    // TODO: 调用更新接口
    message.success('资料更新成功')
    editModalVisible.value = false
  } catch (error) {
    console.error('Update profile failed:', error)
  } finally {
    editLoading.value = false
  }
}

// 修改密码
const passwordModalVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref<FormInstance>()
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string) => {
        if (value !== passwordForm.newPassword) {
          return Promise.reject('两次输入的密码不一致')
        }
        return Promise.resolve()
      },
      trigger: 'blur'
    }
  ]
}

const showPasswordModal = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordModalVisible.value = true
}

const handlePasswordOk = async () => {
  try {
    await passwordFormRef.value?.validate()
    passwordLoading.value = true
    // TODO: 调用修改密码接口
    message.success('密码修改成功')
    passwordModalVisible.value = false
  } catch (error) {
    console.error('Change password failed:', error)
  } finally {
    passwordLoading.value = false
  }
}

const securityItems = [
  {
    title: '登录密码',
    description: '定期修改密码可以保护账号安全',
    button: '修改',
    action: showPasswordModal
  },
  {
    title: '手机绑定',
    description: '绑定手机号后，可以使用手机号登录',
    button: '绑定',
    action: () => message.info('功能开发中')
  },
  {
    title: '邮箱绑定',
    description: '绑定邮箱后，可以使用邮箱登录',
    button: '绑定',
    action: () => message.info('功能开发中')
  }
]

onMounted(() => {
  if (userStore.userInfo) {
    userInfo.value = userStore.userInfo
  }
})
</script>

<style scoped lang="less">
.profile-container {
  .user-info {
    text-align: center;
    padding: 24px 0;

    h2 {
      margin: 16px 0 8px;
      font-size: 20px;
    }

    p {
      color: #999;
      margin-bottom: 16px;
    }
  }
}
</style>
