// Script para animaciones del panel
document.addEventListener("DOMContentLoaded", () => {
  // Animación de entrada para las tarjetas
  const cards = document.querySelectorAll(".card")
  cards.forEach((card, index) => {
    card.style.opacity = "0"
    card.style.transform = "translateY(20px)"

    setTimeout(() => {
      card.style.transition = "all 0.6s ease"
      card.style.opacity = "1"
      card.style.transform = "translateY(0)"
    }, index * 150)
  })

  // Animación para las secciones
  const sections = document.querySelectorAll(".section-card")
  sections.forEach((section, index) => {
    section.style.opacity = "0"
    section.style.transform = "translateY(30px)"

    setTimeout(
      () => {
        section.style.transition = "all 0.8s ease"
        section.style.opacity = "1"
        section.style.transform = "translateY(0)"
      },
      800 + index * 200,
    )
  })

  // Efecto hover mejorado para las tarjetas de ventas
  const salesItems = document.querySelectorAll(".sales-list li")
  salesItems.forEach((item) => {
    item.addEventListener("mouseenter", function () {
      this.style.transform = "translateX(5px)"
    })

    item.addEventListener("mouseleave", function () {
      this.style.transform = "translateX(0)"
    })
  })
})
