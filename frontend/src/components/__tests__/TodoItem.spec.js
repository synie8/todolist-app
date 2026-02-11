import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import TodoItem from '../TodoItem.vue'
import PriorityBadge from '../PriorityBadge.vue'

describe('TodoItem', () => {
  const mockTodo = {
    id: 1,
    title: '测试待办',
    description: '这是一个测试描述',
    completed: false,
    priority: 'HIGH',
    dueDate: '2024-12-31',
    category: {
      id: 1,
      name: '工作',
      color: '#FF5733'
    }
  }

  it('renders todo information correctly', () => {
    const wrapper = mount(TodoItem, {
      props: {
        todo: mockTodo
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    expect(wrapper.find('.todo-title').text()).toBe('测试待办')
    expect(wrapper.find('.todo-description').text()).toBe('这是一个测试描述')
    expect(wrapper.find('.due-date').text()).toContain('2024-12-31')
  })

  it('applies completed class when todo is completed', () => {
    const completedTodo = { ...mockTodo, completed: true }
    const wrapper = mount(TodoItem, {
      props: {
        todo: completedTodo
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    expect(wrapper.find('.todo-item').classes()).toContain('completed')
  })

  it('emits toggle event when checkbox is clicked', async () => {
    const wrapper = mount(TodoItem, {
      props: {
        todo: mockTodo
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    await wrapper.find('.todo-checkbox').trigger('change')

    expect(wrapper.emitted('toggle')).toBeTruthy()
    expect(wrapper.emitted('toggle')[0]).toEqual([mockTodo.id])
  })

  it('emits edit event when edit button is clicked', async () => {
    const wrapper = mount(TodoItem, {
      props: {
        todo: mockTodo
      },
      global: {
        components: {
          PriorityBadge
        },
        stubs: {
          'el-button': {
            template: '<button @click="$emit(\'click\')"><slot /></button>'
          }
        }
      }
    })

    const buttons = wrapper.findAll('button')
    await buttons[0].trigger('click')

    expect(wrapper.emitted('edit')).toBeTruthy()
    expect(wrapper.emitted('edit')[0]).toEqual([mockTodo])
  })

  it('emits delete event when delete button is clicked', async () => {
    const wrapper = mount(TodoItem, {
      props: {
        todo: mockTodo
      },
      global: {
        components: {
          PriorityBadge
        },
        stubs: {
          'el-button': {
            template: '<button @click="$emit(\'click\')"><slot /></button>'
          }
        }
      }
    })

    const buttons = wrapper.findAll('button')
    await buttons[1].trigger('click')

    expect(wrapper.emitted('delete')).toBeTruthy()
    expect(wrapper.emitted('delete')[0]).toEqual([mockTodo])
  })

  it('does not render description when not provided', () => {
    const todoWithoutDescription = { ...mockTodo, description: null }
    const wrapper = mount(TodoItem, {
      props: {
        todo: todoWithoutDescription
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    expect(wrapper.find('.todo-description').exists()).toBe(false)
  })

  it('does not render due date when not provided', () => {
    const todoWithoutDueDate = { ...mockTodo, dueDate: null }
    const wrapper = mount(TodoItem, {
      props: {
        todo: todoWithoutDueDate
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    expect(wrapper.find('.due-date').exists()).toBe(false)
  })

  it('does not render category tag when category is not provided', () => {
    const todoWithoutCategory = { ...mockTodo, category: null }
    const wrapper = mount(TodoItem, {
      props: {
        todo: todoWithoutCategory
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    expect(wrapper.findAll('.el-tag').length).toBe(1) // Only priority badge
  })

  it('renders PriorityBadge component', () => {
    const wrapper = mount(TodoItem, {
      props: {
        todo: mockTodo
      },
      global: {
        components: {
          PriorityBadge
        }
      }
    })

    expect(wrapper.findComponent(PriorityBadge).exists()).toBe(true)
    expect(wrapper.findComponent(PriorityBadge).props('priority')).toBe('HIGH')
  })
})
