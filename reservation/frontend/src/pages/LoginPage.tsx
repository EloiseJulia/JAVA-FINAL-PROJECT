import { Button, Card, Form, Input, message, Typography } from 'antd';
import { useNavigate } from 'react-router-dom';
import { login } from '../api/auth';
import { useAuth } from '../hooks/useAuth';

const { Title } = Typography;

function LoginPage() {
  const { login: doLogin } = useAuth();
  const navigate = useNavigate();

  const onFinish = async (values: any) => {
    try {
      const res = await login(values.username, values.password);
      doLogin(res.token, res.username, res.role);
      message.success('Logged in');
      navigate('/restaurants');
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Login failed');
    }
  };

  return (
    <Card style={{ maxWidth: 420, margin: '0 auto' }}>
      <Title level={3}>Login</Title>
      <Form layout="vertical" onFinish={onFinish}>
        <Form.Item name="username" label="Username" rules={[{ required: true }]}>
          <Input />
        </Form.Item>
        <Form.Item name="password" label="Password" rules={[{ required: true }]}>
          <Input.Password />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit" block>
            Login
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}

export default LoginPage;
