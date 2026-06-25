<template>
  <div class="tech-background">
    <canvas ref="canvasRef" class="background-canvas"></canvas>
    <div class="overlay"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref(null)
let animationId = null
let particles = []
let lines = []
let polygons = []

const config = {
  particleCount: 80,
  lineCount: 30,
  polygonCount: 5,
  particleSpeed: 0.5,
  lineSpeed: 0.3,
  polygonSpeed: 0.01
}

class Particle {
  constructor(canvas) {
    this.canvas = canvas
    this.reset()
  }

  reset() {
    this.x = Math.random() * this.canvas.width
    this.y = Math.random() * this.canvas.height
    this.size = Math.random() * 2 + 1
    this.speedX = (Math.random() - 0.5) * config.particleSpeed * 2
    this.speedY = (Math.random() - 0.5) * config.particleSpeed * 2
    this.opacity = Math.random() * 0.5 + 0.2
    this.color = this.getRandomColor()
  }

  getRandomColor() {
    const colors = [
      'rgba(99, 102, 241, ',  // indigo-500
      'rgba(168, 85, 247, ',  // violet-500
      'rgba(59, 130, 246, ',  // blue-500
      'rgba(139, 92, 246, ',  // purple-500
      'rgba(34, 211, 238, '   // cyan-400
    ]
    return colors[Math.floor(Math.random() * colors.length)]
  }

  update() {
    this.x += this.speedX
    this.y += this.speedY

    if (this.x < 0 || this.x > this.canvas.width) this.speedX *= -1
    if (this.y < 0 || this.y > this.canvas.height) this.speedY *= -1
  }

  draw(ctx) {
    ctx.beginPath()
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2)
    ctx.fillStyle = this.color + this.opacity + ')'
    ctx.fill()

    ctx.beginPath()
    ctx.arc(this.x, this.y, this.size * 2, 0, Math.PI * 2)
    ctx.fillStyle = this.color + (this.opacity * 0.3) + ')'
    ctx.fill()
  }
}

class Line {
  constructor(canvas) {
    this.canvas = canvas
    this.reset()
  }

  reset() {
    this.startX = Math.random() * this.canvas.width
    this.startY = Math.random() * this.canvas.height
    this.length = Math.random() * 200 + 100
    this.angle = Math.random() * Math.PI * 2
    this.speed = (Math.random() - 0.5) * config.lineSpeed
    this.opacity = Math.random() * 0.3 + 0.1
    this.color = this.getRandomColor()
  }

  getRandomColor() {
    const colors = [
      'rgba(99, 102, 241, ',
      'rgba(168, 85, 247, ',
      'rgba(59, 130, 246, '
    ]
    return colors[Math.floor(Math.random() * colors.length)]
  }

  update() {
    this.angle += this.speed * 0.02
    this.startX += Math.sin(this.angle * 2) * 0.5
    this.startY += Math.cos(this.angle * 2) * 0.5

    if (this.startX < 0) this.startX = this.canvas.width
    if (this.startX > this.canvas.width) this.startX = 0
    if (this.startY < 0) this.startY = this.canvas.height
    if (this.startY > this.canvas.height) this.startY = 0
  }

  draw(ctx) {
    const endX = this.startX + Math.cos(this.angle) * this.length
    const endY = this.startY + Math.sin(this.angle) * this.length

    const gradient = ctx.createLinearGradient(this.startX, this.startY, endX, endY)
    gradient.addColorStop(0, this.color + this.opacity + ')')
    gradient.addColorStop(1, this.color + '0)')

    ctx.beginPath()
    ctx.moveTo(this.startX, this.startY)
    ctx.lineTo(endX, endY)
    ctx.strokeStyle = gradient
    ctx.lineWidth = 1
    ctx.stroke()
  }
}

class Polygon {
  constructor(canvas) {
    this.canvas = canvas
    this.reset()
  }

  reset() {
    this.centerX = Math.random() * this.canvas.width
    this.centerY = Math.random() * this.canvas.height
    this.radius = Math.random() * 80 + 50
    this.sides = Math.floor(Math.random() * 3) + 5
    this.rotation = Math.random() * Math.PI * 2
    this.speed = (Math.random() - 0.5) * config.polygonSpeed
    this.opacity = Math.random() * 0.2 + 0.05
    this.color = this.getRandomColor()
  }

  getRandomColor() {
    const colors = [
      'rgba(99, 102, 241, ',
      'rgba(168, 85, 247, ',
      'rgba(139, 92, 246, '
    ]
    return colors[Math.floor(Math.random() * colors.length)]
  }

  update() {
    this.rotation += this.speed
    this.centerX += Math.sin(this.rotation) * 0.3
    this.centerY += Math.cos(this.rotation) * 0.3

    if (this.centerX < this.radius) this.centerX = this.radius
    if (this.centerX > this.canvas.width - this.radius) this.centerX = this.canvas.width - this.radius
    if (this.centerY < this.radius) this.centerY = this.radius
    if (this.centerY > this.canvas.height - this.radius) this.centerY = this.canvas.height - this.radius
  }

  draw(ctx) {
    ctx.beginPath()
    for (let i = 0; i < this.sides; i++) {
      const angle = (i / this.sides) * Math.PI * 2 + this.rotation
      const x = this.centerX + Math.cos(angle) * this.radius
      const y = this.centerY + Math.sin(angle) * this.radius
      if (i === 0) {
        ctx.moveTo(x, y)
      } else {
        ctx.lineTo(x, y)
      }
    }
    ctx.closePath()
    ctx.strokeStyle = this.color + this.opacity + ')'
    ctx.lineWidth = 1
    ctx.stroke()

    ctx.beginPath()
    const innerRadius = this.radius * 0.6
    for (let i = 0; i < this.sides; i++) {
      const angle = (i / this.sides) * Math.PI * 2 + this.rotation + Math.PI / this.sides
      const x = this.centerX + Math.cos(angle) * innerRadius
      const y = this.centerY + Math.sin(angle) * innerRadius
      if (i === 0) {
        ctx.moveTo(x, y)
      } else {
        ctx.lineTo(x, y)
      }
    }
    ctx.closePath()
    ctx.strokeStyle = this.color + (this.opacity * 0.5) + ')'
    ctx.lineWidth = 0.5
    ctx.stroke()
  }
}

const initCanvas = () => {
  const canvas = canvasRef.value
  if (!canvas) return

  canvas.width = window.innerWidth
  canvas.height = window.innerHeight

  particles = []
  lines = []
  polygons = []

  for (let i = 0; i < config.particleCount; i++) {
    particles.push(new Particle(canvas))
  }

  for (let i = 0; i < config.lineCount; i++) {
    lines.push(new Line(canvas))
  }

  for (let i = 0; i < config.polygonCount; i++) {
    polygons.push(new Polygon(canvas))
  }
}

const drawGrid = (ctx, canvas) => {
  const gridSize = 50
  ctx.strokeStyle = 'rgba(99, 102, 241, 0.05)'
  ctx.lineWidth = 1

  for (let x = 0; x <= canvas.width; x += gridSize) {
    ctx.beginPath()
    ctx.moveTo(x, 0)
    ctx.lineTo(x, canvas.height)
    ctx.stroke()
  }

  for (let y = 0; y <= canvas.height; y += gridSize) {
    ctx.beginPath()
    ctx.moveTo(0, y)
    ctx.lineTo(canvas.width, y)
    ctx.stroke()
  }
}

const drawScanLine = (ctx, canvas, time) => {
  const y = (time * 0.05) % (canvas.height + 200) - 100
  
  const gradient = ctx.createLinearGradient(0, y - 100, 0, y + 100)
  gradient.addColorStop(0, 'rgba(99, 102, 241, 0)')
  gradient.addColorStop(0.5, 'rgba(99, 102, 241, 0.15)')
  gradient.addColorStop(1, 'rgba(99, 102, 241, 0)')

  ctx.fillStyle = gradient
  ctx.fillRect(0, y - 100, canvas.width, 200)
}

const drawConnections = (ctx) => {
  for (let i = 0; i < particles.length; i++) {
    for (let j = i + 1; j < particles.length; j++) {
      const dx = particles[i].x - particles[j].x
      const dy = particles[i].y - particles[j].y
      const distance = Math.sqrt(dx * dx + dy * dy)

      if (distance < 150) {
        const opacity = (1 - distance / 150) * 0.15
        ctx.beginPath()
        ctx.moveTo(particles[i].x, particles[i].y)
        ctx.lineTo(particles[j].x, particles[j].y)
        ctx.strokeStyle = `rgba(99, 102, 241, ${opacity})`
        ctx.lineWidth = 0.5
        ctx.stroke()
      }
    }
  }
}

const animate = (time) => {
  const canvas = canvasRef.value
  const ctx = canvas?.getContext('2d')
  if (!canvas || !ctx) return

  ctx.fillStyle = '#0a0a1a'
  ctx.fillRect(0, 0, canvas.width, canvas.height)

  drawGrid(ctx, canvas)
  
  polygons.forEach(polygon => {
    polygon.update()
    polygon.draw(ctx)
  })

  lines.forEach(line => {
    line.update()
    line.draw(ctx)
  })

  drawConnections(ctx)

  particles.forEach(particle => {
    particle.update()
    particle.draw(ctx)
  })

  drawScanLine(ctx, canvas, time)

  animationId = requestAnimationFrame(animate)
}

const handleResize = () => {
  const canvas = canvasRef.value
  if (canvas) {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight

    particles.forEach(p => p.canvas = canvas)
    lines.forEach(l => l.canvas = canvas)
    polygons.forEach(p => p.canvas = canvas)
  }
}

onMounted(() => {
  initCanvas()
  animate(0)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.tech-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  z-index: 0;
  background: #0a0a1a;
}

.background-canvas {
  display: block;
  width: 100%;
  height: 100%;
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(ellipse at center, rgba(15, 15, 30, 0.3) 0%, rgba(10, 10, 26, 0.8) 70%);
  pointer-events: none;
}
</style>