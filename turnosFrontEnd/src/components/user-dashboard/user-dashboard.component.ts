import { Component, ChangeDetectionStrategy, inject, signal, effect, computed } from '@angular/core';
import { ApiService } from '../../services/api.service';
import { Service, Availability, Appointment } from '../../models/data.models';

type UserTab = 'appointments' | 'services' | 'availability';

@Component({
  selector: 'app-user-dashboard',
  templateUrl: './user-dashboard.component.html',
  styleUrl: './user-dashboard.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UserDashboardComponent {
  apiService = inject(ApiService);
  
  appointmentsByDayMap = signal<Map<string, Appointment[]>>(new Map());
  displayDate = signal<Date>(new Date());
  services = signal<Service[]>([]);
  availability = signal<Availability[]>([]);
  
  isLoading = signal(true);
  currentTab = signal<UserTab>('appointments');

  // State for adding a new service
  showAddServiceForm = signal(false);
  newServiceName = signal('');
  newServicePrice = signal(0);
  newServiceDuration = signal(30);

  // State for editing a service
  editingService = signal<Service | null>(null);
  deletingServiceId = signal<number | null>(null);

  // State for editing availability
  editingAvailability = signal<Availability | null>(null);

  // State for rescheduling an appointment
  reschedulingAppointment = signal<Appointment | null>(null);
  newAppointmentDate = signal('');

  constructor() {
    effect(() => {
      this.loadDataForTab(this.currentTab());
    });
  }

  async loadDataForTab(tab: UserTab) {
    this.isLoading.set(true);
    const currentUser = this.apiService.currentUser();
    if (!currentUser) {
      this.isLoading.set(false);
      return;
    }

    switch (tab) {
      case 'appointments':
        const allAppointments = await this.apiService.getAppointmentsForUser(currentUser.id);
        this.groupAppointmentsByDay(allAppointments);
        break;
      case 'services':
        this.services.set(await this.apiService.getServices());
        break;
      case 'availability':
        this.availability.set(await this.apiService.getAvailability());
        break;
    }
    this.isLoading.set(false);
  }
  
  private groupAppointmentsByDay(appointments: Appointment[]) {
    const upcomingAppointments = appointments.filter(a => a.status === 'confirmed');
    
    const grouped = upcomingAppointments.reduce((acc, appt) => {
      const dateKey = new Date(appt.date).toISOString().split('T')[0]; // "YYYY-MM-DD"

      if (!acc.has(dateKey)) {
        acc.set(dateKey, []);
      }
      acc.get(dateKey)!.push(appt);
      return acc;
    }, new Map<string, Appointment[]>());
    
    this.appointmentsByDayMap.set(grouped);
    
    // Find the best initial date to show
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const todayKey = this.getDateKey(today);

    const sortedDateKeys = [...this.appointmentsByDayMap().keys()]
        .filter(key => key >= todayKey)
        .sort();

    if (sortedDateKeys.length > 0) {
        const [year, month, day] = sortedDateKeys[0].split('-').map(Number);
        this.displayDate.set(new Date(year, month - 1, day));
    } else {
        this.displayDate.set(today);
    }
  }

  selectTab(tab: UserTab) {
    this.currentTab.set(tab);
  }
  
  appointmentsForDisplayDate = computed(() => {
    const date = this.displayDate();
    const dateKey = this.getDateKey(date);
    return this.appointmentsByDayMap().get(dateKey) || [];
  });
  
  formattedDisplayDate = computed(() => {
      return this.displayDate().toLocaleDateString('es-ES', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
  });

  displayDateForInput = computed(() => {
      const date = this.displayDate();
      const tempDate = new Date(date.getTime() - (date.getTimezoneOffset() * 60000));
      return tempDate.toISOString().split('T')[0];
  });
  
  // Date Navigation
  goToPreviousDay() {
      this.displayDate.update(d => {
          const newDate = new Date(d);
          newDate.setDate(d.getDate() - 1);
          return newDate;
      });
  }

  goToNextDay() {
      this.displayDate.update(d => {
          const newDate = new Date(d);
          newDate.setDate(d.getDate() + 1);
          return newDate;
      });
  }

  handleDateChange(event: Event) {
      const newDateStr = (event.target as HTMLInputElement).value;
      if (newDateStr) {
          const [year, month, day] = newDateStr.split('-').map(Number);
          const localDate = new Date(year, month - 1, day);
          this.displayDate.set(localDate);
      }
  }

  // Appointment Management
  async finishAppointment(id: number) {
    await this.apiService.finishAppointment(id);
    this.reschedulingAppointment.set(null);
    this.loadDataForTab('appointments'); // Reload appointments
  }

  async cancelAppointment(id: number) {
    await this.apiService.cancelAppointment(id);
    this.reschedulingAppointment.set(null);
    this.loadDataForTab('appointments');
  }

  startReschedule(appointment: Appointment) {
    this.reschedulingAppointment.set(appointment);
    // Format date for datetime-local input, adjusting for local timezone
    const date = new Date(appointment.date);
    const timezoneOffset = date.getTimezoneOffset() * 60000; //offset in milliseconds
    const localISOTime = new Date(date.getTime() - timezoneOffset).toISOString().slice(0, 16);
    this.newAppointmentDate.set(localISOTime);
  }

  cancelReschedule() {
    this.reschedulingAppointment.set(null);
    this.newAppointmentDate.set('');
  }

  async confirmReschedule() {
    const appointment = this.reschedulingAppointment();
    const newDate = this.newAppointmentDate();
    if (appointment && newDate) {
      await this.apiService.rescheduleAppointment(appointment.id, new Date(newDate).toISOString());
      this.cancelReschedule();
      this.loadDataForTab('appointments');
    }
  }

  // Service Management
  async addService() {
    if (this.newServiceName() && this.newServicePrice() > 0 && this.newServiceDuration() > 0) {
      const newService = await this.apiService.addService({
        name: this.newServiceName(),
        price: this.newServicePrice(),
        duration: this.newServiceDuration()
      });
      this.services.update(services => [...services, newService]);
      this.resetAddServiceForm();
    }
  }

  resetAddServiceForm() {
    this.showAddServiceForm.set(false);
    this.newServiceName.set('');
    this.newServicePrice.set(0);
    this.newServiceDuration.set(30);
  }

  startEditService(service: Service) {
    this.editingService.set({ ...service });
  }

  cancelEditService() {
    this.editingService.set(null);
  }
  
  updateEditingServiceField(field: keyof Omit<Service, 'id'>, event: Event) {
    const inputElement = event.target as HTMLInputElement;
    const value = field === 'name' ? inputElement.value : Number(inputElement.value);
    
    this.editingService.update(service => {
        if (!service) return null;
        return { ...service, [field]: value };
    });
  }

  async saveService() {
    const serviceToUpdate = this.editingService();
    if (serviceToUpdate) {
      const updatedService = await this.apiService.updateService(serviceToUpdate);
      this.services.update(services => 
        services.map(s => s.id === updatedService.id ? updatedService : s)
      );
      this.cancelEditService();
    }
  }

  startDelete(serviceId: number) {
    this.deletingServiceId.set(serviceId);
  }

  cancelDelete() {
    this.deletingServiceId.set(null);
  }

  async confirmDelete() {
    const idToDelete = this.deletingServiceId();
    if (idToDelete) {
      await this.apiService.deleteService(idToDelete);
      this.services.update(services => services.filter(s => s.id !== idToDelete));
      this.cancelDelete();
    }
  }

  // Availability Management
  editAvailability(day: Availability) {
    // Deep copy to prevent mutating the original signal value until saved
    this.editingAvailability.set(JSON.parse(JSON.stringify(day)));
  }

  cancelEdit() {
    this.editingAvailability.set(null);
  }

  async saveAvailability() {
    const updatedDay = this.editingAvailability();
    if (!updatedDay) return;

    // Filter out invalid time blocks before saving
    updatedDay.timeBlocks = updatedDay.timeBlocks.filter(block => block.startTime && block.endTime && block.startTime < block.endTime);

    await this.apiService.updateAvailability(updatedDay);
    this.availability.update(days => days.map(d => d.id === updatedDay.id ? updatedDay : d));
    this.editingAvailability.set(null);
  }

  addTimeBlock() {
    this.editingAvailability.update(day => {
      if (day) {
        day.timeBlocks.push({ id: Date.now(), startTime: '', endTime: '' });
      }
      return day;
    });
  }

  removeTimeBlock(blockId: number) {
    this.editingAvailability.update(day => {
      if (day) {
        day.timeBlocks = day.timeBlocks.filter(block => block.id !== blockId);
      }
      return day;
    });
  }

  updateTimeBlock(blockId: number, field: 'startTime' | 'endTime', event: Event) {
    const value = (event.target as HTMLInputElement).value;
    this.editingAvailability.update(day => {
      if (day) {
        const block = day.timeBlocks.find(b => b.id === blockId);
        if (block) {
          block[field] = value;
        }
      }
      return day;
    });
  }
  
  toggleDayEnabled(event: Event) {
    const isChecked = (event.target as HTMLInputElement).checked;
     this.editingAvailability.update(day => {
      if (day) {
        day.enabled = isChecked;
        if (!isChecked) {
          day.timeBlocks = [];
        }
      }
      return day;
    });
  }
  
  private getDateKey(date: Date): string {
    const keyDate = new Date(date);
    keyDate.setHours(0, 0, 0, 0);
    return keyDate.toISOString().split('T')[0];
  }

  getFormattedTime(dateString: string): string {
    return new Date(dateString).toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' });
  }
}