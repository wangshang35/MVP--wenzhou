import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import Vant from 'vant'
import 'vant/lib/index.css'
import './theme/variables.css'
import { permissionDirective, roleDirective } from './directives/permission.js'

const app = createApp(App)

app.use(router)
app.use(ElementPlus)
app.use(Vant)

app.directive('permission', permissionDirective)
app.directive('role', roleDirective)

app.mount('#app')
