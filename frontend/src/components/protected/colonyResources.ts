import { Droplet, Snowflake, Mountain, Gem } from '@lucide/vue'

// Sample values shared by the dashboard and Storybook.
export const resources = {
  water: { name: 'Wasser', stock: 360, production: '-60/h', capacity: 1200, icon: Droplet },
  ice: { name: 'Eis', stock: 4820, production: '+120/h', capacity: 8000, icon: Snowflake },
  iron: { name: 'Eisen', stock: 1240, production: '+80/h', capacity: 3000, icon: Mountain },
  silicon: { name: 'Silizium', stock: 790, production: '+15/h', capacity: 1500, icon: Gem },
}
