export type RestaurantTable = {
  id: number;
  tableNumber: string;
  capacity: number;
};

export type Restaurant = {
  id: number;
  name: string;
  address: string;
  phone: string;
  openTime: string;
  closeTime: string;
  tables?: RestaurantTable[];
};

export type AvailabilitySlot = {
  tableId: number;
  tableNumber: string;
  capacity: number;
  available: boolean;
};

export type Reservation = {
  id: number;
  reservationDate: string;
  startTime: string;
  partySize: number;
  status: string;
  restaurantTable?: RestaurantTable;
  customer?: {
    id: number;
    name: string;
    email: string;
  };
};
