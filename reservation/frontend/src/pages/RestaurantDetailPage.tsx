import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { Alert, Button, DatePicker, List, Space, Spin, Tag, TimePicker, Typography } from 'antd';
import dayjs from 'dayjs';
import { fetchAvailability, fetchRestaurant } from '../api/restaurants';
import { AvailabilitySlot, Restaurant } from '../types';

const { Title } = Typography;

function RestaurantDetailPage() {
  const { id } = useParams();
  const [restaurant, setRestaurant] = useState<Restaurant | null>(null);
  const [slots, setSlots] = useState<AvailabilitySlot[]>([]);
  const [loading, setLoading] = useState(false);
  const [date, setDate] = useState(dayjs().add(1, 'day'));
  const [time, setTime] = useState(dayjs('12:00', 'HH:mm'));

  useEffect(() => {
    const load = async () => {
      if (!id) return;
      const data = await fetchRestaurant(Number(id));
      setRestaurant(data);
    };
    load();
  }, [id]);

  const checkAvailability = async () => {
    if (!id || !date || !time) return;
    setLoading(true);
    try {
      const data = await fetchAvailability(Number(id), date.format('YYYY-MM-DD'), time.format('HH:mm'));
      setSlots(data);
    } catch (err) {
      setSlots([]);
    } finally {
      setLoading(false);
    }
  };

  if (!restaurant) return <Spin />;

  return (
    <div>
      <Title level={3}>{restaurant.name}</Title>
      <div>{restaurant.address}</div>
      <div>Phone: {restaurant.phone}</div>
      <Space style={{ marginTop: 16 }}>
        <DatePicker value={date} onChange={(d) => d && setDate(d)} />
        <TimePicker format="HH:mm" value={time} onChange={(t) => t && setTime(t)} minuteStep={15} />
        <Button type="primary" onClick={checkAvailability}>
          Check Availability
        </Button>
      </Space>

      <div style={{ marginTop: 16 }}>
        {loading ? (
          <Spin />
        ) : slots.length === 0 ? (
          <Alert type="info" message="No availability loaded yet" />
        ) : (
          <List
            bordered
            dataSource={slots}
            renderItem={(slot) => (
              <List.Item>
                <Space>
                  <strong>{slot.tableNumber}</strong>
                  <Tag color={slot.available ? 'green' : 'red'}>
                    {slot.available ? 'Available' : 'Unavailable'}
                  </Tag>
                  <span>Capacity: {slot.capacity}</span>
                </Space>
              </List.Item>
            )}
          />
        )}
      </div>
    </div>
  );
}

export default RestaurantDetailPage;
