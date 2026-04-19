import { Component, ChangeDetectionStrategy, inject, signal, effect, computed } from '@angular/core';
import { ApiService } from '../../services/api.service';
import { User, Appointment } from '../../models/data.models';

type AdminTab = 'users' | 'appointments';
type AppointmentStatus = 'confirmed' | 'cancelled' | 'finished';

interface GroupedAppointment {
  staffId: number;
  staffName: string;
  appointments: Appointment[];
  counts: {
    confirmed: number;
    cancelled: number;
    finished: number;
    total: number;
  };
}

@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AdminDashboardComponent {
  apiService = inject(ApiService);
  
  users = signal<User[]>([]);
  allAppointments = signal<(Appointment & { staffName?: string })[]>([]);
  
  isLoading = signal(true);
  currentTab = signal<AdminTab>('appointments');

  // State for filtering appointments
  statusFilter = signal<AppointmentStatus | 'all'>('all');
  startDateFilter = signal<string | null>(null);
  endDateFilter = signal<string | null>(null);

  // State for adding a new user
  showAddUserForm = signal(false);
  newUserName = signal('');
  newUserUsername = signal('');
  newUserPassword = signal('');

  // State for editing a user
  editingUser = signal<User | null>(null);
  
  private filteredAppointments = computed(() => {
    const appointments = this.allAppointments();
    const status = this.statusFilter();
    const startDateStr = this.startDateFilter();
    const endDateStr = this.endDateFilter();

    // 1. Filter by status
    let filtered = status === 'all'
      ? appointments
      : appointments.filter(appt => appt.status === status);

    // 2. Filter by date range
    if (!startDateStr && !endDateStr) {
      return filtered;
    }
    
    const startBoundary = startDateStr ? new Date(`${startDateStr}T00:00:00.000Z`) : null;
    const endBoundary = endDateStr ? new Date(`${endDateStr}T23:59:59.999Z`) : null;

    return filtered.filter(appt => {
      const apptDate = new Date(appt.date);
      const isAfterStart = startBoundary ? apptDate >= startBoundary : true;
      const isBeforeEnd = endBoundary ? apptDate <= endBoundary : true;
      return isAfterStart && isBeforeEnd;
    });
  });

  groupedAppointments = computed(() => {
    const appointments = this.filteredAppointments();
    
    // FIX: Explicitly typing the accumulator `acc` to prevent type inference issues with `reduce`.
    const grouped = appointments.reduce((acc: { [key: number]: GroupedAppointment }, appt) => {
      if (!acc[appt.userId]) {
        acc[appt.userId] = {
          staffId: appt.userId,
          staffName: appt.staffName || 'Usuario Desconocido',
          appointments: [],
          counts: { confirmed: 0, cancelled: 0, finished: 0, total: 0 }
        };
      }
      acc[appt.userId].appointments.push(appt);
      acc[appt.userId].counts[appt.status]++;
      acc[appt.userId].counts.total++;
      return acc;
    }, {} as { [key: number]: GroupedAppointment });

    // FIX: Explicitly typing the sort callback parameters `a` and `b` to `GroupedAppointment`
    // because TypeScript was inferring them as `unknown` when using `Object.values` on an indexed object type.
    return Object.values(grouped).sort((a: GroupedAppointment, b: GroupedAppointment) => a.staffName.localeCompare(b.staffName));
  });

  constructor() {
    effect(() => {
      this.loadDataForTab(this.currentTab());
    });
  }

  async loadDataForTab(tab: AdminTab) {
    this.isLoading.set(true);
    switch (tab) {
      case 'users':
        this.users.set(await this.apiService.getUsers());
        break;
      case 'appointments':
        const allAppointments = await this.apiService.getAllAppointments();
        this.allAppointments.set(allAppointments);
        break;
    }
    this.isLoading.set(false);
  }

  selectTab(tab: AdminTab) {
    this.currentTab.set(tab);
  }

  // User Management
  startEditUser(user: User) {
    // Clone the user to avoid mutating the original object in the signal
    this.editingUser.set({ ...user });
  }

  cancelEditUser() {
    this.editingUser.set(null);
  }

  updateEditingUserField(field: 'name' | 'username' | 'password', event: Event) {
    const value = (event.target as HTMLInputElement).value;
    this.editingUser.update(user => {
      if (!user) return null;
      return { ...user, [field]: value };
    });
  }

  toggleEditingUserStatus() {
    this.editingUser.update(user => {
      if (!user) return null;
      return { ...user, enabled: !user.enabled };
    });
  }

  async saveUser() {
    const userToUpdate = this.editingUser();
    if (userToUpdate) {
      await this.apiService.updateUser(userToUpdate);
      this.users.update(users => 
        users.map(u => (u.id === userToUpdate.id ? userToUpdate : u))
      );
      this.cancelEditUser();
    }
  }

  resetAddUserForm() {
    this.showAddUserForm.set(false);
    this.newUserName.set('');
    this.newUserUsername.set('');
    this.newUserPassword.set('');
  }

  async handleAddUser() {
    if (!this.newUserName() || !this.newUserUsername() || !this.newUserPassword()) {
      return;
    }
    await this.apiService.addUser({
      name: this.newUserName(),
      username: this.newUserUsername(),
      password: this.newUserPassword(),
    });
    this.resetAddUserForm();
    this.users.set(await this.apiService.getUsers()); // Refresh user list
  }
  
  // Appointment Filtering
  setFilter(status: AppointmentStatus | 'all') {
    this.statusFilter.set(status);
  }

  handleDateChange(type: 'start' | 'end', event: Event) {
      const value = (event.target as HTMLInputElement).value;
      if (type === 'start') {
          this.startDateFilter.set(value || null);
      } else {
          this.endDateFilter.set(value || null);
      }
  }

  clearDateFilter() {
      this.startDateFilter.set(null);
      this.endDateFilter.set(null);
  }

  getFormattedDate(dateString: string): string {
    return new Date(dateString).toLocaleString('es-ES', {
        year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit'
    });
  }
}
