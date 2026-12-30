import type { Component } from 'vue'
import { Droplet, Snowflake, Mountain, Gem } from '@lucide/vue'

export type Stocks = Record<
  string,
  {
    name: string
    stock: number
    capacity: number
    production: number
    icon: string | Component
  }
>

// Sample values shared by the dashboard and Storybook.
export const resources = {
  water: { name: 'Wasser', stock: 360, production: -60, capacity: 1200, icon: Droplet },
  ice: { name: 'Eis', stock: 4820, production: 120, capacity: 8000, icon: Snowflake },
  iron: { name: 'Eisen', stock: 1240, production: 80, capacity: 3000, icon: Mountain },
  silicon: { name: 'Silizium', stock: 790, production: 15, capacity: 1500, icon: Gem },
}

export const normalSupply = { ...resources, water: { ...resources.water, production: 40 } }
