export default {
  mounted(el, binding) {
    const requiredRoles = binding.value
    if (!requiredRoles || !requiredRoles.length) return
    let roleCode = ''
    try {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      roleCode = user.roleCode || ''
    } catch { /* ignore */ }
    if (!requiredRoles.includes(roleCode)) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
