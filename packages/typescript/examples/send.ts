import { TaifaMail } from '@taifamail/sdk';

const taifamail = new TaifaMail({ apiKey: process.env.TAIFA_MAIL_API_KEY! });

const res = await taifamail.emails.send({
  from: { email: 'hello@yourdomain.com', name: 'Your Shop' },
  to: 'customer@example.com',
  subject: 'Your receipt',
  html: '<h1>Thank you</h1><p>Your order is confirmed.</p>',
  text: 'Thank you. Your order is confirmed.',
  tags: ['receipt'],
});

console.log('queued:', res.id, res.status);
