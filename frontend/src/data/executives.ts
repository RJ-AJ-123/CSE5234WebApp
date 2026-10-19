import personalImage1 from '../assets/static_image/personal_img1.png';
import yujieAvatar from '../assets/static_image/yujie-yang-avatar.svg';

// Use imported assets or web URLs for imageUrl, not Windows filesystem paths.
export const EXECUTIVES = [
  {
    id: 'member-1',
    name: 'Yuxiang Duan',
    email: 'duan.373@osu.edu',
    jobTitle: 'Software Engineer',
    education: 'Ohio State University, B.S. Computer Science',
    experience: 'Developed an e-commerce website using React and TypeScript, including product browsing, a shopping cart, checkout forms, and responsive page layouts.',
    passion: 'Building scalable web applications and solving complex problems.',
    imageUrl: personalImage1,
  },
  {
    id: 'member-2',
    name: 'Yujie Yang',
    email: 'yang.6467@osu.edu',
    jobTitle: 'Software Engineer',
    education: 'Ohio State University, B.S. Computer Science',
    experience: 'Developed a consistent, responsive footer for a React and TypeScript e-commerce website, integrating shared navigation, store branding, and accessible links across the shopping and checkout pages.',
    passion: 'Building intuitive web interfaces and creating consistent, accessible experiences across devices.',
    imageUrl: yujieAvatar,
  },
  {
    id: 'member-3',
    name: '',
    email: '',
    jobTitle: '',
    education: '',
    experience: '',
    passion: '',
    imageUrl: '',
  },
];
