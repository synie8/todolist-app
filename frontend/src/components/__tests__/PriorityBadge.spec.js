import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import PriorityBadge from '../PriorityBadge.vue'

describe('PriorityBadge', () => {
  it('renders correctly with HIGH priority', () => {
    const wrapper = mount(PriorityBadge, {
      props: {
        priority: 'HIGH'
      }
    })

    expect(wrapper.text()).toBe('高')
    expect(wrapper.find('.el-tag').classes()).toContain('el-tag--danger')
  })

  it('renders correctly with MEDIUM priority', () => {
    const wrapper = mount(PriorityBadge, {
      props: {
        priority: 'MEDIUM'
      }
    })

    expect(wrapper.text()).toBe('中')
    expect(wrapper.find('.el-tag').classes()).toContain('el-tag--warning')
  })

  it('renders correctly with LOW priority', () => {
    const wrapper = mount(PriorityBadge, {
      props: {
        priority: 'LOW'
      }
    })

    expect(wrapper.text()).toBe('低')
    expect(wrapper.find('.el-tag').classes()).toContain('el-tag--info')
  })

  it('handles unknown priority gracefully', () => {
    const wrapper = mount(PriorityBadge, {
      props: {
        priority: 'UNKNOWN'
      }
    })

    expect(wrapper.text()).toBe('UNKNOWN')
    expect(wrapper.find('.el-tag').classes()).toContain('el-tag--info')
  })

  it('handles missing priority prop', () => {
    const wrapper = mount(PriorityBadge, {
      props: {
        priority: undefined
      }
    })

    expect(wrapper.find('.el-tag').exists()).toBe(true)
  })
})
