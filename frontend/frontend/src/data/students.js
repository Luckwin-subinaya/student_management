export const DEPARTMENTS = [
  { id: 1, name: "Computer Science" },
  { id: 2, name: "Electronics" },
  { id: 3, name: "Mechanical" },
  { id: 4, name: "Civil" },
  { id: 5, name: "Information Technology" },
];

export const INITIAL_STUDENTS = [
  { id: 101, registerNumber: "CS-101", name: "Aarav Kumar", email: "aarav.kumar@example.com", departmentId: 1, cgpa: 8.9 },
  { id: 102, registerNumber: "EC-102", name: "Meena Lakshmi", email: "meena.l@example.com", departmentId: 2, cgpa: 9.2 },
  { id: 103, registerNumber: "ME-103", name: "Rahul Sharma", email: "rahul.s@example.com", departmentId: 3, cgpa: 7.4 },
  { id: 104, registerNumber: "IT-104", name: "Priya Nair", email: "priya.nair@example.com", departmentId: 5, cgpa: 8.1 },
  { id: 105, registerNumber: "CS-105", name: "Karthik Raj", email: "karthik.raj@example.com", departmentId: 1, cgpa: 6.8 },
  { id: 106, registerNumber: "CV-106", name: "Divya Menon", email: "divya.m@example.com", departmentId: 4, cgpa: 8.5 },
];

export function getDepartmentName(departmentId) {
  const department = DEPARTMENTS.find((item) => item.id === Number(departmentId));
  return department ? department.name : "Unknown department";
}
