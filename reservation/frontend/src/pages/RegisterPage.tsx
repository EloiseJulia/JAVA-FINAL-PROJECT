import { Button, Card, Form, Input, message, Typography } from 'antd';
import { useNavigate } from 'react-router-dom';
import { register } from '../api/auth';
import { useAuth } from '../hooks/useAuth';

const { Title } = Typography;

function RegisterPage() {
  const { login } = useAuth();
  const navigate = useNavigate();

  const onFinish = async (values: any) => {
    try {
      const res = await register(values.username, values.email, values.password);
      login(res.token, res.username, res.role);
      message.success('Registered and logged in');
      navigate('/restaurants');
    } catch (err: any) {
      message.error(err.response?.data?.message || 'Register failed');
    }
  };

  return (
    <Card style={{ maxWidth: 420, margin: '0 auto' }}>
      <Title level={3}>Register</Title>
      <Form layout="vertical" onFinish={onFinish}>
        <Form.Item name="username" label="Username" rules={[{ required: true }]}>
          <Input />
        </Form.Item>
        <Form.Item name="email" label="Email" rules={[{ required: true }, { type: 'email' }]}>
          <Input />
        </Form.Item>
        <Form.Item
          name="password"
          label="Password"
          rules={[
            { required: true },
            { min: 8, message: 'At least 8 characters' },
            {
              pattern: /(?=.*[A-Z])(?=.*[a-z])(?=.*\d)(?=.*[^A-Za-z0-9])/,
              message: 'Uppercase, lowercase, number, special char required'
            }
          ]}
        >
          <Input.Password />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit" block>
            Register
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}

export default RegisterPage;
