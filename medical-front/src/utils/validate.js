/**
 * 验证手机号
 */
export function validatePhone(phone) {
  const reg = /^1[3-9]\d{9}$/
  return reg.test(phone)
}

/**
 * 验证身份证号
 */
export function validateIdCard(idCard) {
  const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/
  return reg.test(idCard)
}

/**
 * 验证邮箱
 */
export function validateEmail(email) {
  const reg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  return reg.test(email)
}

/**
 * 验证正整数
 */
export function validatePositiveInteger(num) {
  const reg = /^[1-9]\d*$/
  return reg.test(num)
}

/**
 * 验证金额（保留两位小数）
 */
export function validateMoney(money) {
  const reg = /^[0-9]+(.[0-9]{1,2})?$/
  return reg.test(money)
}