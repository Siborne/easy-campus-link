const tabs = document.querySelectorAll('.preview-tab')
const panels = document.querySelectorAll('.preview-panel')

const activate = (target) => {
  tabs.forEach((tab) => {
    const active = tab.dataset.target === target
    tab.classList.toggle('active', active)
    tab.setAttribute('aria-selected', String(active))
  })
  panels.forEach((panel) => {
    panel.classList.toggle('active', panel.id === `preview-${target}`)
  })
}

tabs.forEach((tab) => {
  tab.addEventListener('click', () => activate(tab.dataset.target))
})

const architectureTabs = document.querySelectorAll('.architecture-tab')
const architecturePanels = document.querySelectorAll('.architecture-panel')

const activateArchitecture = (target) => {
  architectureTabs.forEach((tab) => {
    const active = tab.dataset.target === target
    tab.classList.toggle('active', active)
    tab.setAttribute('aria-selected', String(active))
  })
  architecturePanels.forEach((panel) => {
    panel.classList.toggle('active', panel.id === `architecture-${target}`)
  })
}

architectureTabs.forEach((tab) => {
  tab.addEventListener('click', () => activateArchitecture(tab.dataset.target))
})

const revealTargets = document.querySelectorAll(
  '.feature, .flow-step, .screen, .tech-card, .cta'
)

if ('IntersectionObserver' in window) {
  revealTargets.forEach((element) => {
    element.style.opacity = '0'
    element.style.transform = 'translateY(16px)'
    element.style.transition = 'opacity 500ms ease, transform 500ms ease'
  })

  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return
      entry.target.style.opacity = '1'
      entry.target.style.transform = 'translateY(0)'
      observer.unobserve(entry.target)
    })
  }, { threshold: 0.12 })

  revealTargets.forEach((element) => observer.observe(element))
}
