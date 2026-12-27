import { definePreset, palette } from '@primeuix/themes'
import Aura from '@primeuix/themes/aura'

export const theme = definePreset(Aura, {
  semantic: {
    primary: palette('{slate}'),
    colorScheme: {
      light: {
        primary: {
          color: '#1e4976',
          contrastColor: '#ffffff',
          hoverColor: '#173a5e',
          activeColor: '#122e4a',
        },
      },
    },
  },
})
