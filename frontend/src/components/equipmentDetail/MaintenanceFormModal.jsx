
import { useState, useEffect } from "react";

import Modal from "../common/Modal";
import Button from "../forms/inputs/Button";
import MaintenanceForm from "./MaintenanceForm.jsx";

import { useData } from "@context/DataContext";
import * as maintenanceService from "@services/maintenanceService";


const initialData = {
    maintenanceType: "",
    requestedByPersonId: "",
    scheduledAt: "",
    description: "",
    notes: ""
};



const MaintenanceFormModal = ({
    equip,
    selectedAction,
    setSelectedAction,
    onSuccess
}) => {

    const isEdit = selectedAction.action === "edit";

    const { people } = useData();

    const [data, setData] = useState({...initialData});
    const [isLoading, setIsLoading] = useState(isEdit);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState(null);
    const [loadError, setLoadError] = useState(null);
    const [hasErrors, setHasErrors] = useState(false);


    // Select options

    const personOptions = people
        .filter(p => p.active)
        .map(p => ({
            value: p.id,
            label: `${p.firstName} ${p.lastName}`
        }));


    // Fetch maintenance detail for edit

    useEffect(() => {

        if (!isEdit) return;

        const fetchMaintenance = async () => {

            try {

                const result = await maintenanceService.getMaintenanceById(selectedAction.record.id);

                setData({
                    maintenanceType: result.maintenanceType,
                    requestedByPersonId: result.requestedByPersonId,
                    scheduledAt: result.scheduledAt?.slice(0, 16) || "",
                    description: result.description || "",
                    notes: result.notes || ""
                });

            } catch (err) {

                setLoadError("Failed to load maintenance record.");

            } finally {

                setIsLoading(false);

            }
        };

        fetchMaintenance();

    }, [isEdit, selectedAction]);




    // Validation

    const isValid = () => {

        return (
            data.maintenanceType !== "" &&
            Number(data.requestedByPersonId) > 0 &&
            data.scheduledAt !== ""
        );

    };


    // Submit form

    const handleSubmit = async (domEvent) => {

        domEvent.preventDefault();

        if (!isValid()) {
            setHasErrors(true);
            setError(null);
            return;
        }

        setHasErrors(false);
        setError(null);
        setIsSubmitting(true);

        const request = {
            maintenanceType: data.maintenanceType,
            requestedByPersonId: Number(data.requestedByPersonId),
            scheduledAt: data.scheduledAt,
            description: data.description.trim(),
            notes: data.notes.trim()
        };

        try {

            if (isEdit) {

                await maintenanceService.updateMaintenance(
                    selectedAction.record.id,
                    request
                );

            } else {

                const newMaintenance = {
                    ...request,
                    equipmentId: equip.id,
                    startImmediately: false
                };

                await maintenanceService.createMaintenance(
                    newMaintenance
                );

            }

            await onSuccess();

        } catch (err) {

            setError(err.response?.data?.message || err.message);

        } finally {

            setIsSubmitting(false);

        }
    };


    return (
        <Modal title={isEdit ? "Edit Maintenance." : "New Maintenance."}>

            {isLoading && (
                <p>Loading maintenance record...</p>
            )}

            {loadError && (
                <p className="form-error">{loadError}</p>
            )}

            {!isLoading && !loadError && (

                <form
                    className="maintenance-form"
                    onSubmit={handleSubmit}
                >

                    <MaintenanceForm
                        maintenanceData={data}
                        setMaintenanceData={setData}
                        personOptions={personOptions}
                        hasErrors={hasErrors}
                    />

                    {error && (
                        <p className="form-error">{error}</p>
                    )}

                    <div className="form-operation">

                        <Button
                            id="submit-maintenance"
                            type="submit"
                            label={isEdit ? "Save Changes" : "Schedule Maintenance"}
                            disabled={isSubmitting}
                        />

                        <Button
                            id="cancel-maintenance-form"
                            label="Cancel"
                            handleClick={() => setSelectedAction(null)}
                            disabled={isSubmitting}
                        />

                    </div>

                </form>
            )}

            {(isLoading || loadError) && (
                <Button
                    id="close-maintenance-form"
                    label="Close"
                    handleClick={() => setSelectedAction(null)}
                />
            )}

        </Modal>
    );
};

export default MaintenanceFormModal;
