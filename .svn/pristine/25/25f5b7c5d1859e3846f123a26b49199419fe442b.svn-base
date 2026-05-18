import { Layout } from '@/utils/routerHelper'

const { t } = useI18n()

const wmsRouter: AppRouteRecordRaw[] = [
  {
    path: '/wms',
    component: Layout,
    name: 'WMS',
    meta: {
      title: '物资管理',
      icon: 'ep:box',
      alwaysShow: true
    },
    children: [
      {
        path: 'unit',
        name: 'WmsUnit',
        component: () => import('@/views/wms/unit/index.vue'),
        meta: {
          title: '单位管理',
          icon: 'ep:scale-to-original'
        }
      },
      {
        path: 'project',
        name: 'WmsProject',
        redirect: '/wms/project/list',
        meta: {
          title: '项目管理',
          icon: 'ep:folder-opened',
          alwaysShow: true
        },
        children: [
          {
            path: 'list',
            name: 'WmsProjectList',
            component: () => import('@/views/wms/project/index.vue'),
            meta: {
              title: '项目列表',
              icon: 'ep:list'
            }
          },
          {
            path: 'my-project',
            name: 'WmsMyProject',
            component: () => import('@/views/wms/project/MyProject.vue'),
            meta: {
              title: '我的项目',
              icon: 'ep:ticket'
            }
          },
          {
            path: 'project-out-review',
            name: 'WmsProjectOutReview',
            component: () => import('@/views/wms/project/projectOut/index.vue'),
            meta: {
              title: '出库审核',
              icon: 'ep:document-checked'
            }
          },
          {
            path: 'project-out-detail',
            name: 'WmsProjectOutDetail',
            component: () => import('@/views/wms/project/projectOut/ProjectOutDetail.vue'),
            meta: {
              title: '出库明细',
              icon: 'ep:document'
            }
          }
        ]
      },
      {
        path: 'product',
        name: 'WmsProduct',
        redirect: '/wms/product/list',
        meta: {
          title: '产品管理',
          icon: 'ep:goods',
          alwaysShow: true
        },
        children: [
          {
            path: 'list',
            name: 'WmsProductList',
            component: () => import('@/views/wms/product/index.vue'),
            meta: {
              title: '产品列表',
              icon: 'ep:list'
            }
          },
          {
            path: 'product-in',
            name: 'WmsProductIn',
            redirect: '/wms/product/product-in/index',
            meta: {
              title: '产品入库',
              icon: 'ep:upload',
              alwaysShow: true
            },
            children: [
              {
                path: 'index',
                name: 'WmsProductInList',
                component: () => import('@/views/wms/productIn/index.vue'),
                meta: {
                  title: '产品入库列表',
                  icon: 'ep:list'
                }
              }
            ]
          },
          {
            path: 'product-check',
            name: 'WmsProductCheck',
            redirect: '/wms/product/product-check/index',
            meta: {
              title: '产品盘点',
              icon: 'ep:document-checked',
              alwaysShow: true
            },
            children: [
              {
                path: 'index',
                name: 'WmsProductCheckList',
                component: () => import('@/views/wms/productCheck/index.vue'),
                meta: {
                  title: '产品盘点列表',
                  icon: 'ep:list'
                }
              }
            ]
          }
        ]
      }
    ]
  }
]

export default wmsRouter
