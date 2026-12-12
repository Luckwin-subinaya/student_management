# React + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Oxc](https://oxc.rs)
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/)

## React Compiler

The React Compiler is enabled on this template. See [this documentation](https://react.dev/learn/react-compiler) for more information.

Note: This will impact Vite dev & build performances.
You can also try [the experimental native React Compiler support in plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react/README.md#rust-react-compiler) by using `compiler: true` in the plugin options instead of using the Babel plugin.

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.

## Run with the backend

Start the Spring Boot API on `http://localhost:8080`, then run:

```sh
npm install
npm run dev
```

Vite forwards authentication, student, course, attendance, and admin requests to the API. The frontend has no public registration page: superadmins create departments, assign department admin accounts, and create courses; department admins manage their students.

Student accounts can browse their department's available courses and enroll when seats are open.

After sign-in, every role opens its dashboard. Students see their own student details and messages from their department, with a link to courses. Department admins see their department details, student management, attendance overview, and a form to broadcast messages to their students. Superadmins get shortcuts to department/admin and course management.
