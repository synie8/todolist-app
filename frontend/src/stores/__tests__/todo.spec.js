import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useTodoStore } from '../todo'
import axios from '../../api/axios'

vi.mock('../../api/axios')

describe('Todo Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('initializes with default state', () => {
    const store = useTodoStore()

    expect(store.todos).toEqual([])
    expect(store.loading).toBe(false)
    expect(store.filters).toEqual({
      category: null,
      completed: null,
      priority: null,
      search: '',
      sort: 'createdAt',
      order: 'desc'
    })
  })

  describe('fetchTodos', () => {
    it('fetches todos successfully', async () => {
      const mockTodos = [
        { id: 1, title: '待办1', completed: false },
        { id: 2, title: '待办2', completed: true }
      ]

      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      await store.fetchTodos()

      expect(store.todos).toEqual(mockTodos)
      expect(store.loading).toBe(false)
      expect(axios.get).toHaveBeenCalledWith('/todos', {
        params: {
          sort: 'createdAt',
          order: 'desc'
        }
      })
    })

    it('applies filters when fetching todos', async () => {
      const mockTodos = [{ id: 1, title: '待办1', completed: false }]
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      store.filters = {
        category: 1,
        completed: false,
        priority: 'HIGH',
        search: '测试',
        sort: 'dueDate',
        order: 'asc'
      }

      await store.fetchTodos()

      expect(axios.get).toHaveBeenCalledWith('/todos', {
        params: {
          category: 1,
          completed: false,
          priority: 'HIGH',
          search: '测试',
          sort: 'dueDate',
          order: 'asc'
        }
      })
    })

    it('sets loading to false even if request fails', async () => {
      axios.get.mockRejectedValue(new Error('Network error'))

      const store = useTodoStore()

      try {
        await store.fetchTodos()
      } catch (error) {
        // Expected to throw
      }

      expect(store.loading).toBe(false)
    })
  })

  describe('createTodo', () => {
    it('creates a new todo and refreshes the list', async () => {
      const newTodo = { title: '新待办', description: '描述' }
      const createdTodo = { id: 1, ...newTodo }
      const mockTodos = [createdTodo]

      axios.post.mockResolvedValue({ data: createdTodo })
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      const result = await store.createTodo(newTodo)

      expect(axios.post).toHaveBeenCalledWith('/todos', newTodo)
      expect(axios.get).toHaveBeenCalled()
      expect(result).toEqual(createdTodo)
      expect(store.todos).toEqual(mockTodos)
    })
  })

  describe('updateTodo', () => {
    it('updates a todo and refreshes the list', async () => {
      const updatedTodo = { title: '更新的待办', completed: true }
      const mockResponse = { data: { id: 1, ...updatedTodo } }
      const mockTodos = [mockResponse.data]

      axios.put.mockResolvedValue(mockResponse)
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      const result = await store.updateTodo(1, updatedTodo)

      expect(axios.put).toHaveBeenCalledWith('/todos/1', updatedTodo)
      expect(axios.get).toHaveBeenCalled()
      expect(result).toEqual(mockResponse.data)
    })
  })

  describe('toggleTodo', () => {
    it('toggles todo completion status and refreshes the list', async () => {
      const mockTodos = [{ id: 1, title: '待办1', completed: true }]

      axios.patch.mockResolvedValue({})
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      await store.toggleTodo(1)

      expect(axios.patch).toHaveBeenCalledWith('/todos/1/toggle')
      expect(axios.get).toHaveBeenCalled()
      expect(store.todos).toEqual(mockTodos)
    })
  })

  describe('deleteTodo', () => {
    it('deletes a todo and refreshes the list', async () => {
      const mockTodos = []

      axios.delete.mockResolvedValue({})
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      await store.deleteTodo(1)

      expect(axios.delete).toHaveBeenCalledWith('/todos/1')
      expect(axios.get).toHaveBeenCalled()
      expect(store.todos).toEqual(mockTodos)
    })
  })

  describe('setFilters', () => {
    it('updates filters and fetches todos', async () => {
      const mockTodos = []
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      await store.setFilters({ completed: true, priority: 'HIGH' })

      expect(store.filters.completed).toBe(true)
      expect(store.filters.priority).toBe('HIGH')
      expect(store.filters.category).toBe(null) // Unchanged
      expect(axios.get).toHaveBeenCalled()
    })

    it('merges new filters with existing ones', async () => {
      const mockTodos = []
      axios.get.mockResolvedValue({ data: mockTodos })

      const store = useTodoStore()
      store.filters.category = 1

      await store.setFilters({ completed: true })

      expect(store.filters.category).toBe(1)
      expect(store.filters.completed).toBe(true)
    })
  })

  describe('filteredTodos getter', () => {
    it('returns todos from state', () => {
      const store = useTodoStore()
      const mockTodos = [
        { id: 1, title: '待办1' },
        { id: 2, title: '待办2' }
      ]

      store.todos = mockTodos

      expect(store.filteredTodos).toEqual(mockTodos)
    })
  })
})
