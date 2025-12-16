# Restaurant Reservation System - Frontend Bonus 🎨

**Appendix to Final Project**  
**Bonus Points: +25 points maximum**

---

## 🎯 Objective

Create a simple web interface to interact with your REST API.

**You are NOT frontend developers.** The goal is to build a working demo, not a production app. You will learn by doing, with AI assistance.

---

## ⚠️ Golden Rule

> **Make it WORK before making it BEAUTIFUL.**

Don't lose your time with design (UI/UX) at first

---

## 🚀 The Approach: Learn by Building

You don't need to master frontend before starting. Instead:

1. **Understand the core concepts** (30 min reading)
2. **Use AI to generate code** (with the right prompts)
3. **Understand what the AI generated** (ask it to explain)
4. **Debug with AI when stuck**
5. **Learn deeper later** (after your demo works)

---

## 📚 Core Concepts to Understand First

Before prompting AI, spend 30 minutes understanding these concepts. You don't need to master them—just know what they mean.

### 1. How Vue/React Works (Pick One)

| Concept        | What It Means                                       |
| -------------- | --------------------------------------------------- |
| **Components** | Reusable UI blocks (like LEGO pieces)               |
| **Props**      | Data passed from parent to child component          |
| **State**      | Data that can change and triggers UI updates        |
| **Reactivity** | UI automatically updates when data changes          |
| **Events**     | User actions (click, submit) that trigger functions |

### 2. Atomic Design (5 min read)

A way to organize components from small to large:

```
Atoms → Molecules → Organisms → Pages

Button → SearchBar → Header → HomePage
(small)                        (large)
```

**Why care?** It helps you structure your project logically.

📖 Quick read: search "Atomic Design Brad Frost" (10 min article)

### 3. Clean Organization

```
src/
├── components/    ← Reusable pieces (buttons, cards, forms)
├── pages/         ← Full pages (Home, Restaurant, Reservations)
├── services/      ← API calls (keep them separate!)
└── App.vue        ← Main entry point
```

**Rule:** One component = One file = One responsibility

---

## 🤖 Prompting AI Effectively

### Step 1: Setup Prompt

Use this template to start your project:

```
I'm a backend developer building a demo frontend for my REST API.
I'm using [Vue 3 / React] with [Component Library URL].

My API base URL is: http://localhost:8080

I have these endpoints:
- GET /api/restaurants - list all restaurants
- GET /api/restaurants/{id} - restaurant details
- POST /api/reservations - create reservation
- GET /api/customers/{id}/reservations - customer's reservations
- DELETE /api/reservations/{id} - cancel reservation

Help me create a simple, clean project structure.
I want to understand the code, so:
- Keep it simple (I'm a beginner in frontend)
- Add comments explaining key parts
- Use clear naming conventions
- Separate API calls into a service file
```

### Step 2: Component Library (Recommended)

Don't write CSS from scratch. Use a component library.

**💡 Prefer libraries where you OWN the code** (like shadcn/ui). The components are copied into your project—you can read, modify, and learn from them.

**For React:**

| Library            | Why Choose It                                                                        |
| ------------------ | ------------------------------------------------------------------------------------ |
| **shadcn/ui** ⭐   | You own the code (copied to your project). Best for learning. https://ui.shadcn.com/ |
| **Ant Design** 🇨🇳  | Very popular in China, excellent docs. https://ant-design.antgroup.com/              |
| **Arco Design** 🇨🇳 | By ByteDance, great Chinese support. https://arco.design/                            |

**For Vue 3:**

| Library                | Why Choose It                                                        |
| ---------------------- | -------------------------------------------------------------------- |
| **shadcn-vue** ⭐      | Vue port of shadcn/ui, you own the code. https://www.shadcn-vue.com/ |
| **Element Plus** 🇨🇳    | Most popular Vue library in China. https://element-plus.org/zh-CN/   |
| **Arco Design Vue** 🇨🇳 | By ByteDance, excellent Chinese docs. https://arco.design/vue/       |

**Include in your prompt:**

```
Use shadcn/ui (https://ui.shadcn.com/) for UI components.
I want to own the component code in my project so I can understand it.
Use their Table, Form, Button, and Dialog components.
```

### Step 3: Build Page by Page

Don't ask for everything at once. Go step by step:

```
Prompt 1: "Create a page that displays a list of restaurants
          from GET /api/restaurants. Just show name and address
          in a simple table."

[Test it, make sure it works]

Prompt 2: "Add a click action on each restaurant row that
          shows restaurant details in a modal/dialog."

[Test it, make sure it works]

Prompt 3: "Create a reservation form with fields:
          customerId, tableId, date, time, numberOfGuests.
          Connect it to POST /api/reservations."

[Continue...]
```

---

## 🐛 Debugging with AI

When something breaks (it will), use this prompt template:

```
I have an error in my Vue/React app.

Error message:
[paste the exact error from browser console]

My code:
[paste the relevant component code]

What I was trying to do:
[explain in simple terms]

Please explain:
1. What is causing this error?
2. How do I fix it?
3. How can I avoid this in the future?
```

### Common Issues to Google/Ask AI:

- "CORS error when calling API" → Backend configuration needed
- "Cannot read property of undefined" → Data not loaded yet
- "Component not rendering" → Check imports and registration
- "API call not working" → Check browser Network tab first

---

## ✅ Minimum Deliverables

To get bonus points, your frontend must:

- [ ] Display list of restaurants
- [ ] Show restaurant details (tables, capacity)
- [ ] Create a reservation (working form)
- [ ] Display reservations for a customer
- [ ] Cancel a reservation
- [ ] Show error messages when API fails
- [ ] Show loading state while fetching data

---

## 🎯 Summary

1. **Read 30 min** about Vue/React basics + Atomic Design
2. **Pick a component library** (don't write CSS)
3. **Prompt AI** with clear context and your API details
4. **Build page by page** (test each before moving on)
5. **Debug with AI** when stuck
6. **Understand your code** (ask AI to explain)

---

## 📖 Quick Resources (30 min total)

### Bilibili (哔哩哔哩) 🇨🇳

**Vue 3:**

- 峰华前端工程师 - Vue 3 tutorials (clear explanations)
- 技术胖 - Vue practical tutorials
- 黑马程序员 - Vue 3 complete course

**React:**

- 前端亮亮 - React crash course (very popular, 137 万+ views)
- 李立超老师 - React fundamentals
- 奇乐编程学院 - React 10-minute quick start

**Search on Bilibili:**

- "Vue3 快速入门" (Vue 3 quick start)
- "React 入门教程" (React beginner tutorial)
- "前端组件库使用" (Frontend component library usage)

### Other Resources

- Atomic Design: bradfrost.com/blog/post/atomic-web-design
- Your chosen component library's "Getting Started" page
- 掘金 (juejin.cn) - Chinese tech articles

---

## 💼 Basic Frontend Interview Questions

When you apply for jobs in China, interviewers often ask basic frontend questions even for backend positions. Here are common questions you should understand:

### Fundamental Concepts (基础概念)

| Question                                                  | What They Want to Know                          |
| --------------------------------------------------------- | ----------------------------------------------- |
| What is the difference between `var`, `let`, and `const`? | Scope and hoisting understanding                |
| What is the Virtual DOM? Why do Vue/React use it?         | Framework fundamentals                          |
| What is the component lifecycle?                          | Understanding of mounting, updating, destroying |
| What is two-way data binding (双向绑定)?                  | Core Vue concept                                |
| What is the difference between `v-if` and `v-show`?       | Conditional rendering                           |
| What does `:key` do in `v-for`?                           | List rendering optimization                     |

### API & Communication (接口通信)

| Question                                                     | What They Want to Know     |
| ------------------------------------------------------------ | -------------------------- |
| What is the difference between GET and POST?                 | HTTP basics                |
| What is CORS? How do you solve CORS errors?                  | Cross-origin understanding |
| What is the difference between synchronous and asynchronous? | JS fundamentals            |
| What is a Promise? What about async/await?                   | Async programming          |

### CSS Basics (CSS 基础)

| Question                                                  | What They Want to Know   |
| --------------------------------------------------------- | ------------------------ |
| How do you center an element vertically and horizontally? | CSS layout skills        |
| What is the box model?                                    | CSS fundamentals         |
| What is Flexbox?                                          | Modern CSS layout        |
| What is the difference between `px`, `em`, `rem`?         | Responsive design basics |

### How to Prepare

1. **Don't memorize answers** - Understand the concepts
2. **Build your project first** - Real experience beats theory
3. **Use AI to explain concepts you don't understand**
4. **Practice explaining in simple terms** - If you can't explain simply, you don't understand

### Useful Resources for Interview Prep

- 前端面试题宝典: fe.ecool.fun
- 牛客网前端面试题: nowcoder.com
- Search Bilibili: "前端面试题" (frontend interview questions)

---

**Jump in, build, learn, iterate. You've got this! 🚀**
