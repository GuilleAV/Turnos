export interface User {
  id: number;
  name: string;
  username: string;
  // FIX: Corrected a typo in the property definition. `password; string;` has been changed to `password: string;`.
  password: string;
  role: 'user' | 'admin';
  enabled: boolean;
}

export interface Service {
  id: number;
  name:string;
  price: number;
  duration: number; // in minutes
}

export interface Appointment {
  id: number;
  userId: number;
  userName: string;
  serviceId: number;
  serviceName: string;
  date: string; // ISO string format for simplicity
  status: 'confirmed' | 'cancelled' | 'finished';
}

export interface TimeBlock {
  id: number;
  startTime: string; // e.g., '09:00'
  endTime: string;   // e.g., '12:15'
}

export interface Availability {
  id: number;
  dayOfWeek: 'Lunes' | 'Martes' | 'Miércoles' | 'Jueves' | 'Viernes' | 'Sábado' | 'Domingo';
  timeBlocks: TimeBlock[];
  enabled: boolean;
}