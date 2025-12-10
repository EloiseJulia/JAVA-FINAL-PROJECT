import { Button, Card, DatePicker, Form, InputNumber, Select, TimePicker, Typography, message } from 'antd';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { fetchRestaurants } from '../api/restaurants';
import { createReservation } from '../api/reservations';
import { Restaurant, RestaurantTable } from '../types';

const { Title } = Typography;

type OptionTable = {
  value: number;
  label: string;
  capacity: number;
};

function CreateReservationPage() {
  const [restaurants, setRestaurants] = useState<Restaurant[]>([]);
  const [tables, setTables] = useState<OptionTable[]>([]);
  const [selectedRestaurant, setSelectedRestaurant] = useState<number | null>(null);
  const navigate = useNavigate();

  useEffect(() => {
    fetchRestaurants().then((data) => setRestaurants(data));
  }, []);

  const handleRestaurantChange = (id: number) => {
    setSelectedRestaurant(id);
    const restaurant = restaurants.find((r) => r.id === id);
    const mapped =
      restaurant?.tables?.map((t: RestaurantTable) => ({
        value: t.id,
        label: `${t.tableNumber} (cap ${t.capacity})`,
        capacity: t.capacity
      })) || [];
    setTables(mapped);
  };

  const onFinish = async (values: any) => {
    try {
      await createReservation({
        customerId: Number(values.customerId),
        restaurantTableId: Number(values.tableId),
        reservationDate: values.date.format('YYYY-MM-DD'),
        startTime: values.time.format('HH:mm'),
        partySize: Number(values.partySize)
      });
      message.success('Reservation created');
      navigate('/reservations');
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Create failed');
    }
  };

  return (
    <Card>
      <Title level={3}>Book a Table</Title>
      <Form layout="vertical" onFinish={onFinish} initialValues={{ date: dayjs().add(1, 'day') }}>
        <Form.Item label="Customer ID" name="customerId" rules={[{ required: true }]}>
          <InputNumber min={1} style={{ width: '100%' }} />
        </Form.Item>

        <Form.Item label="Restaurant" name="restaurantId" rules={[{ required: true }]}>
          <Select
            placeholder="Select restaurant"
            onChange={handleRestaurantChange}
            options={restaurants.map((r) => ({ value: r.id, label: r.name }))}
          />
        </Form.Item>

        <Form.Item label="Table" name="tableId" rules={[{ required: true }]}>
          <Select placeholder="Select table" disabled={!selectedRestaurant} options={tables} />
        </Form.Item>

        <Form.Item label="Reservation Date" name="date" rules={[{ required: true }]}>
          <DatePicker style={{ width: '100%' }} />
        </Form.Item>

        <Form.Item label="Start Time" name="time" rules={[{ required: true }]}>
          <TimePicker format="HH:mm" style={{ width: '100%' }} minuteStep={15} />
        </Form.Item>

        <Form.Item label="Party Size" name="partySize" rules={[{ required: true }]}>
          <InputNumber min={1} style={{ width: '100%' }} />
        </Form.Item>

        <Form.Item>
          <Button type="primary" htmlType="submit" block>
            Submit
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}

export default CreateReservationPage;
