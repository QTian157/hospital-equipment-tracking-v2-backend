import { useEffect, useState } from 'react';

import Button from '../forms/inputs/Button.jsx';
import HistoryActivity from './HistoryActivity.jsx';

import * as equipmentService from '@services/equipmentService';

const tabs = [
    { id: "all", label: "All activity" },
    { id: "status", label: "Status" },
    { id: "movement", label: "Movement" },
    { id: "assignment", label: "Assignment" }
];

const EquipmentHistory = ({ equip }) => {

    const [statusHistory, setStatusHistory] = useState([]);
    const [movementHistory, setMovementHistory] = useState([]);
    const [assignmentHistory, setAssignmentHistory] = useState([]);

    const [activeTab, setActiveTab] = useState("all");

    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    // Fetch history

    useEffect(() => {

        const fetchHistory = async () => {

            setIsLoading(true);
            setError(null);

            try {

                const [status, movement, assignment] =
                    await Promise.all([
                        equipmentService.getStatusHistory(equip.id),
                        equipmentService.getMovementHistory(equip.id),
                        equipmentService.getAssignmentHistory(equip.id)
                    ]);

                setStatusHistory(status);
                setMovementHistory(movement);
                setAssignmentHistory(assignment);

            } catch (error) {

                setError(
                    error.response?.data?.message || error.message
                );

            } finally {
                setIsLoading(false);
            }
        };

        fetchHistory();

    }, [equip]);

    // Format action names

    const formatAction = (action) => {
        return action.replaceAll("_", " ").toLowerCase();
    };

    // Status history

    const statusItems = statusHistory.map(item => {

        const changes = [];

        if (item.fromUsageStatus !== item.toUsageStatus) {
            changes.push(
                `Usage: ${item.fromUsageStatus} → ${item.toUsageStatus}`
            );
        }

        if (item.fromCleaningStatus !== item.toCleaningStatus) {
            changes.push(
                `Cleaning: ${item.fromCleaningStatus} → ${item.toCleaningStatus}`
            );
        }

        if (item.fromRepairStatus !== item.toRepairStatus) {
            changes.push(
                `Repair: ${item.fromRepairStatus} → ${item.toRepairStatus}`
            );
        }

        return {
            id: `status-${item.id}`,
            type: "status",
            title: formatAction(item.action),
            description: changes.join(" | "),
            changedBy: item.changedByName,
            changedAt: item.changedAt,
            notes: item.notes
        };
    });

    // Movement history

    const movementItems = movementHistory.map(item => ({
        id: `movement-${item.id}`,
        type: "movement",
        title: "Equipment moved",
        description: `${item.fromRoomName || "Unknown"} → ${item.toRoomName}`,
        changedBy: item.movedByName,
        changedAt: item.movedAt,
        notes: item.notes
    }));

    // Assignment history

    const assignmentItems = assignmentHistory.map(item => ({
        id: `assignment-${item.id}`,
        type: "assignment",
        title: formatAction(item.action),
        description: `${item.fromPersonName || "Unassigned"} → ${item.toPersonName || "Unassigned"}`,
        changedBy: item.changedByName,
        changedAt: item.changedAt,
        notes: item.notes
    }));

    // Combine history

    const allHistory = [
        ...statusItems,
        ...movementItems,
        ...assignmentItems
    ];

    // Sort history

    allHistory.sort((a, b) =>
        new Date(b.changedAt) - new Date(a.changedAt)
    );

    // Filter history

    const visibleHistory = allHistory.filter(item =>
        activeTab === "all" || item.type === activeTab
    );

    return (
        <section className="equipment-history">

            <h3>Equipment history.</h3>

            <div className="history-tabs">

                {tabs.map(tab => (
                    <Button
                        key={tab.id}
                        id={`history-${tab.id}`}
                        label={tab.label}
                        classes={
                            activeTab === tab.id
                                ? "history-tab active"
                                : "history-tab"
                        }
                        handleClick={() => setActiveTab(tab.id)}
                    />
                ))}

            </div>

            {isLoading && (
                <p>Loading equipment history...</p>
            )}

            {error && (
                <p className="form-error">{error}</p>
            )}

            {!isLoading && !error && visibleHistory.length === 0 && (
                <p className="history-empty">
                    No history records found.
                </p>
            )}

            {!isLoading && !error && (
                <div className="history-timeline">

                    {visibleHistory.map(item => (
                        <HistoryActivity
                            key={item.id}
                            item={item}
                        />
                    ))}

                </div>
            )}

        </section>
    );
};

export default EquipmentHistory;