import DetailSection from "./DetailSection";
import Button from "../forms/inputs/Button";

import { useEffect, useState } from "react";
import * as maintenanceService from "@services/maintenanceService";
import MaintenanceRecord from "./MaintenanceRecord";

import MaintenanceFormModal from "./MaintenanceFormModal";
import * as equipmentService from "@services/equipmentService";

import MaintenanceActionModal from "./MaintenanceActionModal";

const MaintenanceRecordList = ({
    equip,
    setEquip,
    canEdit,
    canDelete
}) => {

    // State
    const [records, setRecords] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    const [selectedAction, setSelectedAction] = useState(null);


    // Maintenance summary
    const maintenanceInfo = [
        {
            label: "Last Maintenance",
            value: equip.lastMaintenanceAt
                ? new Date(equip.lastMaintenanceAt).toLocaleString()
                : "—"
        },
        {
            label: "Next Scheduled",
            value: equip.nextScheduledAt
                ? new Date(equip.nextScheduledAt).toLocaleString()
                : "—"
        }
    ];

    // Fetch maintenance records
    useEffect(() => {

        const fetchRecords = async () => {

            setIsLoading(true);
            setError(null);

            try {

                const data =
                    await maintenanceService.getMaintenanceByEquipmentId(equip.id);

                setRecords(data);

            } catch (err) {

                setError("Failed to load maintenance records.");

            } finally {

                setIsLoading(false);

            }
        };

        fetchRecords();

    }, [equip]);


    // Handle maintenance actions
    const handleAction = (action, record = null) => {

        setSelectedAction({
            action: action,
            record: record
        });

    };

    const handleSuccess = async () => {

        const data = await equipmentService.getEquipmentById(equip.id);

        setEquip(data);
        setSelectedAction(null);

    };


    return (
        <section className="equipment-maintenance">

            {/* Maintenance Summary */}
            <DetailSection
                title="Maintenance."
                items={maintenanceInfo}
                classes="maintenance-summary"
            />



            {/* Maintenance Records */}
            <div className="maintenance-history">

                <div className="maintenance-history-header">

                    <h4>Maintenance Records</h4>

                    {canEdit && (
                        <Button
                            id="new-maintenance"
                            label="+ New Maintenance"
                            handleClick={() => handleAction("create")}
                        />
                    )}

                </div>

                {isLoading && (
                    <p>Loading maintenance records...</p>
                )}

                {error && (
                    <p className="form-error">{error}</p>
                )}

                {!isLoading && !error && records.length === 0 && (
                    <p className="history-empty">
                        No maintenance records found.
                    </p>
                )}

                {!isLoading && !error && (
                    <div className="maintenance-record-list">

                        {records.map(record => (
                            <MaintenanceRecord
                                key={record.id}
                                record={record}
                                canEdit={canEdit}
                                canDelete={canDelete}
                                onAction={handleAction}
                            />
                        ))}

                    </div>
                )}

            </div>

            {/* Maintenance Form Modal */}
            {selectedAction && canEdit && (
                selectedAction.action === "create" ||
                selectedAction.action === "edit"
            ) && (
                <MaintenanceFormModal
                    equip={equip}
                    selectedAction={selectedAction}
                    setSelectedAction={setSelectedAction}
                    onSuccess={handleSuccess}
                />
            )}
                        

            {/* Maintenance Action Modal */}
            {selectedAction &&
                ["start", "complete", "cancel", "delete"]
                    .includes(selectedAction.action) &&
                (selectedAction.action === "delete" ? canDelete : canEdit) && (

                <MaintenanceActionModal
                    selectedAction={selectedAction}
                    setSelectedAction={setSelectedAction}
                    onSuccess={handleSuccess}
                />
            )}

        </section>
    );
};

export default MaintenanceRecordList;