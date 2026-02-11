import { defineStore } from 'pinia'
import axios from '../api/axios'

export const useTodoStore = defineStore('todo', {
  state: () => ({
    todos: [],
    loading: false,
    filters: {
      category: null,
      completed: null,
      priority: null,
      search: '',
      sort: 'createdAt',
      order: 'desc'
    }
  }),

  getters: {
    filteredTodos: (state) => state.todos
  },

  actions: {
    async fetchTodos() {
      this.loading = true
      try {
        const params = {}
        if (this.filters.category) params.category = this.filters.category
        if (this.filters.completed !== null) params.completed = this.filters.completed
        if (this.filters.priority) params.priority = this.filters.priority
        if (this.filters.search) params.search = this.filters.search
        params.sort = this.filters.sort
        params.order = this.filters.order

        const response = await axios.get('/todos', { params })
        this.todos = response.data
      } finally {
        this.loading = false
      }
    },

    async createTodo(todo) {
      const response = await axios.post('/todos', todo)
      await this.fetchTodos()
      return response.data
    },

    async updateTodo(id, todo) {
      const response = await axios.put(`/todos/${id}`, todo)
      await this.fetchTodos()
      return response.data
    },

    async toggleTodo(id) {
      await axios.patch(`/todos/${id}/toggle`)
      await this.fetchTodos()
    },

    async deleteTodo(id) {
      await axios.delete(`/todos/${id}`)
      await this.fetchTodos()
    },

    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
      this.fetchTodos()
    }
  }
})
