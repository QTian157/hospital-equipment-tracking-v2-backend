import { useEffect, useState } from 'react';

import ErrorPage from '../common/ErrorPage';
import LoadingPage from '../common/LoadingPage';

import * as dashboardService from '@services/dashboardService';

import EquipmentOverview from '../dashboard/EquipmentOverview';
import LifecycleOverview from '../dashboard/LifecycleOverview';
import EquipmentDistribution from '../dashboard/EquipmentDistribution';
import NeedsAttention from '../dashboard/NeedsAttention';
import RecentActivity from '../dashboard/RecentActivity';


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

const {
    equipmentSummary, readinessPercentage,
    usageCounts, cleaningCounts, repairCounts,
    departmentCounts, typeCounts,
    maintenanceSummary,
    recentActivities
} = dashboard;

    return (
        <main className="dashboard-content">

            <div className="dashboard-grid">

                <div className="dashboard-left">

                    <EquipmentOverview
                        equipmentSummary={equipmentSummary}
                        readinessPercentage={readinessPercentage}
                    />

                    <NeedsAttention
                        cleaningCounts={cleaningCounts}
                        repairCounts={repairCounts}
                        maintenanceSummary={maintenanceSummary}
                    />

                </div>

                <div className="dashboard-right">

                    <LifecycleOverview
                        usageCounts={usageCounts}
                        cleaningCounts={cleaningCounts}
                        repairCounts={repairCounts}
                        total={equipmentSummary.total}
                    />

                    <EquipmentDistribution
                        title="Equipment by Department"
                        counts={departmentCounts}
                        total={equipmentSummary.total}
                        showBar={true}
                    />

                    <EquipmentDistribution
                        title="Equipment by Type"
                        counts={typeCounts}
                        total={equipmentSummary.total}
                    />

                </div>

            </div>

            <RecentActivity activities={recentActivities} />

        </main>
    );
};

export default DashboardPage;