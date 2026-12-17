import { create } from 'zustand';

interface User {
  id: number;
  name: string;
  email: string;
  role: string;
  phoneVerified?: boolean;
  emailVerified?: boolean;
}

interface StoreState {
  user: User | null;
  listings: any[];
  setUser: (user: User | null) => void;
  setListings: (listings: any[]) => void;
  location: string | null;
  setLocation: (location: string | null) => void;
}

export const useStore = create<StoreState>((set) => ({
  user: null,
  listings: [],
  setUser: (user) => set({ user }),
  setListings: (listings) => set({ listings }),
  location: null,
  setLocation: (location) => set({ location }),
}));