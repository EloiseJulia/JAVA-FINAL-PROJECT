import { Card, List, Tag, Typography } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { fetchRestaurants } from '../api/restaurants';
import { Restaurant } from '../types';

const { Title, Text } = Typography;

function RestaurantsPage() {
  const [restaurants, setRestaurants] = useState<Restaurant[]>([]);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const data = await fetchRestaurants();
        setRestaurants(data);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  return (
    <div>
      <Title level={3}>Restaurants</Title>
      <List
        loading={loading}
        grid={{ gutter: 16, column: 2 }}
        dataSource={restaurants}
        renderItem={(item) => (
          <List.Item>
            <Card title={item.name} hoverable onClick={() => navigate(`/restaurants/${item.id}`)}>
              <Text>{item.address}</Text>
              <div>
                <Tag color="blue">Open: {item.openTime}</Tag>
                <Tag color="green">Close: {item.closeTime}</Tag>
              </div>
              <div>Phone: {item.phone}</div>
            </Card>
          </List.Item>
        )}
      />
    </div>
  );
}

export default RestaurantsPage;
