// 粒子背景效果
export function initParticles(canvas, ctx, width, height) {
  const particles = [];
  const particleCount = 80;
  
  class Particle {
    constructor() {
      this.x = Math.random() * width;
      this.y = Math.random() * height;
      this.size = Math.random() * 3 + 1;
      this.speedX = Math.random() * 1 - 0.5;
      this.speedY = Math.random() * 1 - 0.5;
      this.color = `rgba(${Math.floor(Math.random() * 100 + 100)}, ${Math.floor(Math.random() * 50 + 150)}, ${Math.floor(Math.random() * 100 + 100)}, ${Math.random() * 0.5 + 0.1})`; // 蓝绿色调
      this.originalColor = this.color;
      this.originalSize = this.size;
      this.vx = Math.random() * 2 - 1;
      this.vy = Math.random() * 2 - 1;
    }
    
    update() {
      this.x += this.speedX;
      this.y += this.speedY;
      
      // 添加边界反弹
      if (this.x > width || this.x < 0) this.speedX *= -1;
      if (this.y > height || this.y < 0) this.speedY *= -1;
      
      // 添加脉动效果
      this.size = this.originalSize + Math.sin(Date.now() * 0.002 + this.x * 0.01) * 0.8;
      
      // 添加颜色变化效果（保持蓝绿色调）
      const hue = (180 + Math.sin(Date.now() * 0.001 + this.x * 0.01) * 30) % 360; // 蓝绿色范围
      const opacity = 0.1 + Math.abs(Math.sin(Date.now() * 0.001 + this.x * 0.01)) * 0.4;
      this.color = `hsla(${hue}, 70%, 60%, ${opacity})`;
    }
    
    draw() {
      ctx.fillStyle = this.color;
      ctx.beginPath();
      ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
      ctx.fill();
      
      // 添加发光效果
      ctx.shadowColor = this.color;
      ctx.shadowBlur = 10;
      ctx.fill();
      ctx.shadowBlur = 0;
    }
  }
  
  // 初始化粒子
  for (let i = 0; i < particleCount; i++) {
    particles.push(new Particle());
  }
  
  // 连接粒子
  function connectParticles() {
    for (let a = 0; a < particles.length; a++) {
      for (let b = a; b < particles.length; b++) {
        const dx = particles[a].x - particles[b].x;
        const dy = particles[a].y - particles[b].y;
        const distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance < 120) {
          const opacity = 0.2 * (1 - distance / 120);
          const hue = (180 + distance * 0.2) % 360; // 蓝绿色范围
          ctx.strokeStyle = `hsla(${hue}, 70%, 60%, ${opacity})`;
          ctx.lineWidth = 0.8 * (1 - distance / 120);
          ctx.beginPath();
          ctx.moveTo(particles[a].x, particles[a].y);
          ctx.lineTo(particles[b].x, particles[b].y);
          ctx.stroke();
        }
      }
    }
  }
  
  // 鼠标交互
  let mouseX = undefined;
  let mouseY = undefined;
  
  canvas.addEventListener('mousemove', (e) => {
    mouseX = e.x;
    mouseY = e.y;
  });
  
  canvas.addEventListener('mouseleave', () => {
    mouseX = undefined;
    mouseY = undefined;
  });
  
  function handleMouseInteraction() {
    if (mouseX !== undefined && mouseY !== undefined) {
      for (let i = 0; i < particles.length; i++) {
        const dx = particles[i].x - mouseX;
        const dy = particles[i].y - mouseY;
        const distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance < 150) {
          const force = (150 - distance) / 100;
          particles[i].x += dx * 0.03 * force;
          particles[i].y += dy * 0.03 * force;
        }
      }
    }
  }
  
  function animate() {
    // 创建渐变背景（蓝紫色调）
    const gradient = ctx.createRadialGradient(
      width / 2, height / 2, 0,
      width / 2, height / 2, Math.max(width, height) / 2
    );
    gradient.addColorStop(0, 'rgba(102, 126, 234, 0.1)');
    gradient.addColorStop(1, 'rgba(118, 75, 162, 0.05)');
    ctx.fillStyle = gradient;
    ctx.fillRect(0, 0, width, height);
    
    for (let i = 0; i < particles.length; i++) {
      particles[i].update();
      particles[i].draw();
    }
    
    connectParticles();
    handleMouseInteraction();
    
    requestAnimationFrame(animate);
  }
  
  animate();
}