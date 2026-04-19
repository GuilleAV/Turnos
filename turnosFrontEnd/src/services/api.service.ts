import { Injectable, signal } from '@angular/core';
import { User, Appointment, Service, Availability } from '../models/data.models';

// Mock data is kept here to be returned by simulated API calls, acting as a temporary in-memory database.
let MOCK_USERS: User[] = [
  { id: 1, name: 'Admin Salón', username: 'admin', password: 'admin123', role: 'admin', enabled: true },
  { id: 2, name: 'Jessica Estilista', username: 'jessica', password: 'pass123', role: 'user', enabled: true },
  { id: 3, name: 'Marcos Peluquero', username: 'marcos', password: 'pass123', role: 'user', enabled: false },
  { id: 4, name: 'Ana Estilista', username: 'ana', password: 'pass123', role: 'user', enabled: true },
];

let MOCK_SERVICES: Service[] = [
    { id: 1, name: 'Corte de Pelo', price: 30, duration: 30 },
    { id: 2, name: 'Tinte', price: 80, duration: 90 },
    { id: 3, name: 'Maquillaje', price: 50, duration: 45 },
    { id: 4, name: 'Peinado', price: 40, duration: 60 },
];

// Helper to create dates relative to today
const today = new Date();
const addDays = (date: Date, days: number) => {
  const result = new Date(date);
  result.setDate(result.getDate() + days);
  return result;
};

let MOCK_APPOINTMENTS: Appointment[] = [
  // Appointments for Jessica (User ID 2)
  { id: 1, userId: 2, userName: 'Laura Pérez', serviceId: 2, serviceName: 'Tinte', date: new Date(addDays(today, 0).setHours(10, 0, 0)).toISOString(), status: 'confirmed' },
  { id: 2, userId: 2, userName: 'Sofía Gómez', serviceId: 1, serviceName: 'Corte de Pelo', date: new Date(addDays(today, 0).setHours(12, 30, 0)).toISOString(), status: 'confirmed' },
  { id: 4, userId: 2, userName: 'David Reyes', serviceId: 1, serviceName: 'Corte de Pelo', date: addDays(today, -3).toISOString(), status: 'cancelled' },
  { id: 6, userId: 2, userName: 'Elena García', serviceId: 3, serviceName: 'Maquillaje', date: addDays(today, -2).toISOString(), status: 'finished' },
  { id: 7, userId: 2, userName: 'Miguel Ángel', serviceId: 1, serviceName: 'Corte de Pelo', date: new Date(addDays(today, 1).setHours(9, 0, 0)).toISOString(), status: 'confirmed' },
  { id: 8, userId: 2, userName: 'Isabel Díaz', serviceId: 4, serviceName: 'Peinado', date: new Date(addDays(today, 1).setHours(11, 0, 0)).toISOString(), status: 'confirmed' },

  // Appointments for Ana (User ID 4)
  { id: 3, userId: 4, userName: 'Carla Nuñez', serviceId: 4, serviceName: 'Peinado', date: new Date(addDays(today, 0).setHours(14, 0, 0)).toISOString(), status: 'confirmed' },
  { id: 5, userId: 4, userName: 'Pedro Martín', serviceId: 1, serviceName: 'Corte de Pelo', date: addDays(today, -1).toISOString(), status: 'finished' },
  { id: 9, userId: 4, userName: 'Lucía Fernández', serviceId: 2, serviceName: 'Tinte', date: new Date(addDays(today, 2).setHours(15, 0, 0)).toISOString(), status: 'confirmed' },
];


let MOCK_AVAILABILITY: Availability[] = [
    { id: 1, dayOfWeek: 'Lunes', enabled: false, timeBlocks: [] },
    { id: 2, dayOfWeek: 'Martes', enabled: true, timeBlocks: [{id: 1, startTime: '09:00', endTime: '12:00'}, {id: 2, startTime: '15:00', endTime: '20:00'}] },
    { id: 3, dayOfWeek: 'Miércoles', enabled: true, timeBlocks: [{id: 3, startTime: '09:00', endTime: '18:00'}] },
    { id: 4, dayOfWeek: 'Jueves', enabled: true, timeBlocks: [{id: 4, startTime: '10:15', endTime: '20:30'}] },
    { id: 5, dayOfWeek: 'Viernes', enabled: true, timeBlocks: [{id: 5, startTime: '10:00', endTime: '20:00'}] },
    { id: 6, dayOfWeek: 'Sábado', enabled: true, timeBlocks: [{id: 6, startTime: '09:00', endTime: '15:00'}] },
    { id: 7, dayOfWeek: 'Domingo', enabled: false, timeBlocks: [] },
]

@Injectable({ providedIn: 'root' })
export class ApiService {
  readonly currentUser = signal<User | null>(null);

  private async simulateNetworkDelay(ms: number = 500) {
    return new Promise(resolve => setTimeout(resolve, ms));
  }

  async login(username: string, password: string): Promise<User | null> {
    await this.simulateNetworkDelay();
    const userToLogin = MOCK_USERS.find(u => u.username === username && u.password === password);
    
    if (userToLogin && userToLogin.enabled) {
        this.currentUser.set(userToLogin);
        return userToLogin;
    }
    
    // If user exists but is not enabled, we can return a specific error case in a real app,
    // but for now, any failure results in null.
    return null;
  }

  logout() {
    this.currentUser.set(null);
  }

  // Appointment Management
  async getAppointmentsForUser(userId: number): Promise<Appointment[]> {
    await this.simulateNetworkDelay();
    return MOCK_APPOINTMENTS.filter(a => a.userId === userId).sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime());
  }

  async getAllAppointments(): Promise<Appointment[]> {
    await this.simulateNetworkDelay();
    // Get users to map names correctly
    const users = await this.getUsers();
    const userMap = new Map(users.map(u => [u.id, u.name]));

    const appointmentsWithStaffName = MOCK_APPOINTMENTS.map(appt => ({
      ...appt,
      staffName: userMap.get(appt.userId) || 'Usuario Desconocido'
    }));

    return [...appointmentsWithStaffName].sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime());
  }

  async finishAppointment(appointmentId: number): Promise<boolean> {
    await this.simulateNetworkDelay();
    const appointment = MOCK_APPOINTMENTS.find(a => a.id === appointmentId);
    if (appointment) {
        appointment.status = 'finished';
    }
    return true;
  }

  async cancelAppointment(appointmentId: number): Promise<boolean> {
    await this.simulateNetworkDelay();
    const appointment = MOCK_APPOINTMENTS.find(a => a.id === appointmentId);
    if (appointment) {
        appointment.status = 'cancelled';
    }
    return true;
  }

  async rescheduleAppointment(appointmentId: number, newDate: string): Promise<boolean> {
    await this.simulateNetworkDelay();
    const appointment = MOCK_APPOINTMENTS.find(a => a.id === appointmentId);
    if (appointment) {
        appointment.date = new Date(newDate).toISOString();
    }
    return true;
  }

  // User Management (Admin)
  async getUsers(): Promise<User[]> {
      await this.simulateNetworkDelay();
      return [...MOCK_USERS];
  }

  async updateUser(updatedUser: User): Promise<User> {
      await this.simulateNetworkDelay();
      MOCK_USERS = MOCK_USERS.map(u => u.id === updatedUser.id ? updatedUser : u);
      return updatedUser;
  }

  async addUser(userData: Pick<User, 'name' | 'username' | 'password'>): Promise<User> {
    await this.simulateNetworkDelay();
    const newId = Math.max(0, ...MOCK_USERS.map(u => u.id)) + 1;
    const newUser: User = {
        ...userData,
        id: newId,
        role: 'user',
        enabled: true
    };
    MOCK_USERS.push(newUser);
    return newUser;
  }
  
  // Service Management (User)
  async getServices(): Promise<Service[]> {
      await this.simulateNetworkDelay();
      return [...MOCK_SERVICES];
  }

  async addService(newService: Omit<Service, 'id'>): Promise<Service> {
      await this.simulateNetworkDelay();
      const newId = Math.max(0, ...MOCK_SERVICES.map(s => s.id)) + 1;
      const serviceToAdd: Service = { ...newService, id: newId };
      MOCK_SERVICES.push(serviceToAdd);
      return serviceToAdd;
  }
  
  async updateService(updatedService: Service): Promise<Service> {
    await this.simulateNetworkDelay();
    MOCK_SERVICES = MOCK_SERVICES.map(s => s.id === updatedService.id ? updatedService : s);
    return updatedService;
  }

  async deleteService(serviceId: number): Promise<boolean> {
      await this.simulateNetworkDelay();
      MOCK_SERVICES = MOCK_SERVICES.filter(s => s.id !== serviceId);
      return true;
  }

  // Availability Management (User)
  async getAvailability(): Promise<Availability[]> {
      await this.simulateNetworkDelay();
      return MOCK_AVAILABILITY.map(a => JSON.parse(JSON.stringify(a))); // Deep copy
  }

  async updateAvailability(updatedAvailability: Availability): Promise<Availability> {
      await this.simulateNetworkDelay();
      MOCK_AVAILABILITY = MOCK_AVAILABILITY.map(a => a.id === updatedAvailability.id ? updatedAvailability : a);
      return updatedAvailability;
  }
}