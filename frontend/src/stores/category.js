import { defineStore } from 'pinia'
import axios from '../api/axios'

export const useCategoryStore = defineStore('category', {
  state: () => ({
    categories: [],
    loading: false
  }),

  actions: {
    async fetchCategories() {
      this.loading = true
      try {
        const response = await axios.get('/categories')
        this.categories = response.data
      } finally {
        this.loading = false
      }
    },

    async createCategory(category) {
      const response = await axios.post('/categories', category)
      await this.fetchCategories()
      return response.data
    },

    async updateCategory(id, category) {
      const response = await axios.put(`/categories/${id}`, category)
      await this.fetchCategories()
      return response.data
    },

    async deleteCategory(id) {
      await axios.delete(`/categories/${id}`)
      await this.fetchCategories()
    }
  }
})
