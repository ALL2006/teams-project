import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore(
  'app',
  () => {
    const collapsed = ref(false)
    const theme = ref<'light' | 'dark'>('light')
    const primaryColor = ref('#1890ff')
    const loading = ref(false)

    const toggleCollapsed = () => {
      collapsed.value = !collapsed.value
    }

    const setTheme = (newTheme: 'light' | 'dark') => {
      theme.value = newTheme
    }

    const setPrimaryColor = (color: string) => {
      primaryColor.value = color
    }

    const setLoading = (value: boolean) => {
      loading.value = value
    }

    return {
      collapsed,
      theme,
      primaryColor,
      loading,
      toggleCollapsed,
      setTheme,
      setPrimaryColor,
      setLoading
    }
  },
  {
    persist: {
      key: 'app-store',
      storage: localStorage
    }
  }
)
