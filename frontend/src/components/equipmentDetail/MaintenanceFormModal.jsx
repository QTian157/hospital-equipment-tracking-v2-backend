
import { useState, useEffect } from "react";

import Modal from "../common/Modal";
import Button from "../forms/inputs/Button";
import Input from "../forms/inputs/Input";
import Select from "../forms/inputs/Select";
import FormItem from "../forms/FormItem";

import { useData } from "@context/DataContext";
import * as maintenanceService from "@services/maintenanceService";


const initialData = {
    maintenanceType: "",
    requestedByPersonId: "",
    scheduledAt: "",
    description: "",
    notes: ""
};

const maintenanceTypeOptions = [
    "CALIBRATION",
    "CORRECTIVE",
    "INSPECTION",
    "PREVENTIVE"
];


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


    // Handle form changes

    const handleDataChange = (domEvent) => {

        const { id, value } = domEvent.target;

        setData(prevData => ({
            ...prevData,
            [id]: value
        }));

    };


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
            setError("Please complete all required fields.");
            return;
        }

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

                    <FormItem>
                        <Select
                            id="maintenanceType"
                            label="Maintenance Type"
                            value={data.maintenanceType}
                            required={true}
                            handleSelected={handleDataChange}
                            selectList={maintenanceTypeOptions}
                        />
                    </FormItem>

                    <FormItem>
                        <Select
                            id="requestedByPersonId"
                            label="Requested By"
                            value={data.requestedByPersonId}
                            required={true}
                            handleSelected={handleDataChange}
                            selectList={personOptions}
                        />
                    </FormItem>

                    <FormItem>
                        <Input
                            id="scheduledAt"
                            label="Scheduled At"
                            type="datetime-local"
                            value={data.scheduledAt}
                            required={true}
                            handleChange={handleDataChange}
                        />
                    </FormItem>

                    <FormItem>
                        <Input
                            id="description"
                            label="Description"
                            value={data.description}
                            handleChange={handleDataChange}
                        />
                    </FormItem>

                    <FormItem>
                        <Input
                            id="notes"
                            label="Notes"
                            value={data.notes}
                            handleChange={handleDataChange}
                        />
                    </FormItem>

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
