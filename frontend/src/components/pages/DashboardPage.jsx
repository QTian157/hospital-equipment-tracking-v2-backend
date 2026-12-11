import { useEffect, useState } from 'react';

import DashboardCard from '../common/DashboardCard';
import ErrorPage from './ErrorPage';
import LoadingPage from './LoadingPage';

import * as dashboardService from '@services/dashboardService';

const DashboardPage = () => {

    const [dashboard, setDashboard] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {

        const fetchDashboard = async () => {
            setIsLoading(true);

            try {
                const data = await dashboardService.getDashboard();

                setDashboard(data);

            } catch (error) {
                setError(
                    error.response?.data?.message ||
                    error.message
                );

            } finally {
                setIsLoading(false);
            }
        };

        fetchDashboard();

    }, []);

    if (isLoading) {
        return <LoadingPage dataName="dashboard" />;
    }

    if (error) {
        return <ErrorPage>{error}</ErrorPage>;
    }

    const { equipmentSummary, readinessPercentage } = dashboard;

    const summaryItems = [
        {
            id: 'total',
            title: 'Total',
            number: equipmentSummary.total
        },
        {
            id: 'available',
            title: 'Available',
            number: equipmentSummary.available
        },
        {
            id: 'inUse',
            title: 'In Use',
            number: equipmentSummary.inUse
        },
        {
            id: 'unavailable',
            title: 'Unavailable',
            number: equipmentSummary.unavailable
        }
    ];

    return (
        <main className="dashboard-content">

            <h1>Equipment Operations.</h1>

            <p className="dashboard-subtitle">
                Real-time readiness, lifecycle status,
                and operational priorities.
            </p>

            <h2>Operational Readiness</h2>

            <div>
                {readinessPercentage.toFixed(1)}%
            </div>

            <p>
                {equipmentSummary.available} of {equipmentSummary.total}
                {' '}assets ready for use
            </p>

            <div className="dashboard-cards">
                {summaryItems.map(item => (
                    <DashboardCard
                        key={item.id}
                        title={item.title}
                        number={item.number}
                    />
                ))}
            </div>

        </main>
    );
};

export default DashboardPage;