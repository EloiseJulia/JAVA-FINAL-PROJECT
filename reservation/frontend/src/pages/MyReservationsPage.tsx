import { Button, List, Space, Tag, Typography, message } from 'antd';
import { useEffect, useState } from 'react';
import dayjs from 'dayjs';
import { cancelReservation, fetchReservations } from '../api/reservations';
import { Reservation } from '../types';
import { useAuth } from '../hooks/useAuth';

const { Title } = Typography;

function MyReservationsPage() {
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [loading, setLoading] = useState(false);
  const { username } = useAuth();

  const load = async () => {
    setLoading(true);
    try {
      const data = await fetchReservations();
      setReservations(data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleCancel = async (id: number) => {
    try {
      await cancelReservation(id);
      message.success('Cancelled');
      load();
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Cancel failed');
    }
  };

  return (
    <div>
      <Title level={3}>My Reservations {username && `(${username})`}</Title>
      <List
        loading={loading}
        dataSource={reservations}
        renderItem={(item) => (
          <List.Item
            actions={[
              item.status !== 'CANCELLED' && (
                <Button danger onClick={() => handleCancel(item.id)} key="cancel">
                  Cancel
                </Button>
              )
            ].filter(Boolean)}
          >
            <List.Item.Meta
              title={
                <Space>
                  <span>
                    {item.reservationDate} {item.startTime}
                  </span>
                  <Tag>{item.status}</Tag>
                </Space>
              }
              description={
                <div>
                  <div>Party size: {item.partySize}</div>
                  <div>Table: {item.restaurantTable?.tableNumber}</div>
                  <div>Created: {dayjs(item.reservationDate).format('YYYY-MM-DD')}</div>
                </div>
              }
            />
          </List.Item>
        )}
      />
    </div>
  );
}

export default MyReservationsPage;
