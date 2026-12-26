
import http from 'k6/http';
import { check } from 'k6';

export const options = {
  scenarios: {
    charge: { executor: 'constant-vus', vus: Number(__ENV.VUS || 10), duration: '20s', gracefulStop: '5s' },
  },
  summaryTrendStats: ['avg', 'min', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'],
  noConnectionReuse: false,
};

export default function () {
  const reponse = http.get('http://localhost:8083/api/clients/1/car/webclient', { tags: { op: 'webclient' } });
  check(reponse, { 'http 200': (r) => r.status === 200 });
}
