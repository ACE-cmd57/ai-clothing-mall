import { getToken } from '@/utils/auth'

const loginPage = "/pages/login"

const whiteList = [
  '/pages/register',
  '/pages/common/webview/index',
  '/pages/index',
  '/pages/category/index',
  '/pages/product/detail',
  '/pages/product/list',
  '/pages/search/index',
  '/pages/cart/cart',
  '/pages/mine/index',
  '/pages/aitryon/index',
  '/pages/aimessage/index'
];
let allowLoginAccess = false;

export function setAllowLoginAccess(value) {
  allowLoginAccess = value
}

function checkWhite(path) {
  return true;
}