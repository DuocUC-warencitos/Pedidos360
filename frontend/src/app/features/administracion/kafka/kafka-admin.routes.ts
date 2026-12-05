import { Routes } from '@angular/router';

import { roleGuard } from '@core/auth/guards/role.guard';

export const kafkaAdminRoutes: Routes = [
	{
		path: '',
		canActivate: [roleGuard],
		data: { roles: ['ADMIN', 'OPERADOR'] },
		loadComponent: () =>
			import('./pages/kafka-admin-page').then((m) => m.KafkaAdminPage),
	},
];
