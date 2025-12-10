import { Layout, Menu, theme } from 'antd';
import { Navigate, Route, Routes, useLocation, useNavigate } from 'react-router-dom';
import {
  DesktopOutlined,
  LoginOutlined,
  LogoutOutlined,
  OrderedListOutlined,
  PlusOutlined,
  ShopOutlined,
  UserAddOutlined
} from '@ant-design/icons';
import RestaurantsPage from './pages/RestaurantsPage';
import RestaurantDetailPage from './pages/RestaurantDetailPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import MyReservationsPage from './pages/MyReservationsPage';
import CreateReservationPage from './pages/CreateReservationPage';
import { useAuth } from './hooks/useAuth';
import './styles.css';

const { Header, Content, Sider } = Layout;

function App() {
  const { token, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const {
    token: { colorBgContainer }
  } = theme.useToken();

  const menuItems = [
    {
      key: '/restaurants',
      icon: <ShopOutlined />,
      label: 'Restaurants',
      onClick: () => navigate('/restaurants')
    },
    {
      key: '/reservations',
      icon: <OrderedListOutlined />,
      label: 'My Reservations',
      onClick: () => navigate('/reservations')
    },
    {
      key: '/create',
      icon: <PlusOutlined />,
      label: 'Book a Table',
      onClick: () => navigate('/create')
    },
    token
      ? {
          key: 'logout',
          icon: <LogoutOutlined />,
          label: 'Logout',
          onClick: () => {
            logout();
            navigate('/login');
          }
        }
      : {
          key: '/login',
          icon: <LoginOutlined />,
          label: 'Login',
          onClick: () => navigate('/login')
        },
    !token && {
      key: '/register',
      icon: <UserAddOutlined />,
      label: 'Register',
      onClick: () => navigate('/register')
    }
  ].filter(Boolean);

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible>
        <div className="logo">Reservation</div>
        <Menu theme="dark" mode="inline" selectedKeys={[location.pathname]} items={menuItems as any} />
      </Sider>
      <Layout>
        <Header style={{ padding: 0, background: colorBgContainer }} />
        <Content style={{ margin: '16px' }}>
          <div style={{ padding: 24, minHeight: 360, background: colorBgContainer }}>
            <Routes>
              <Route path="/" element={<Navigate to="/restaurants" replace />} />
              <Route path="/restaurants" element={<RestaurantsPage />} />
              <Route path="/restaurants/:id" element={<RestaurantDetailPage />} />
              <Route path="/create" element={<CreateReservationPage />} />
              <Route path="/reservations" element={<MyReservationsPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
            </Routes>
          </div>
        </Content>
      </Layout>
    </Layout>
  );
}

export default App;
