
import { useState } from "react";

import Modal from "../common/Modal";
import Button from "../forms/inputs/Button";
import Input from "../forms/inputs/Input";
import FormItem from "../forms/FormItem";

import * as maintenanceService from "@services/maintenanceService";


const actionOptions = {
    start: {
        title: "Start Maintenance.",
        label: "Start Maintenance"
    },
    complete: {
        title: "Complete Maintenance.",
        label: "Complete Maintenance"
    },
    cancel: {
        title: "Cancel Maintenance.",
        label: "Cancel Maintenance"
    },
    delete: {
        title: "Delete Maintenance.",
        label: "Delete Maintenance"
    }
};


const MaintenanceActionModal = ({
    selectedAction,
    setSelectedAction,
    onSuccess
}) => {

    const { action, record } = selectedAction;

    const config = actionOptions[action];

    const [notes, setNotes] = useState("");
    const [performedBy, setPerformedBy] = useState("");

    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState(null);

    const isComplete = action === "complete";
    const isDelete = action === "delete";


    // Submit action

    const handleSubmit = async (domEvent) => {

        domEvent.preventDefault();

        if (isComplete && !performedBy.trim()) {
            setError("Please enter who performed the maintenance.");
            return;
        }

        setError(null);
        setIsSubmitting(true);

        try {

            if (isDelete) {

                await maintenanceService.deleteMaintenance(record.id);

            } else {

                const request = {
                    notes: notes.trim()
                };

                if (isComplete) {
                    request.performedBy = performedBy.trim();
                }

                if (action === "start") {

                    await maintenanceService.startMaintenance(record.id, request);

                } else if (action === "complete") {

                    await maintenanceService.completeMaintenance(record.id, request);

                } else if (action === "cancel") {

                    await maintenanceService.cancelMaintenance(record.id, request);

                } else {

                    throw new Error("Invalid maintenance action.");

                }
            }

            await onSuccess();

        } catch (err) {

            setError(err.response?.data?.message || err.message);

        } finally {

            setIsSubmitting(false);

        }
    };

    return (
        <Modal title={config.title}>

            <form
                className="maintenance-action-form"
                onSubmit={handleSubmit}
            >

                <p>
                    {record.maintenanceType.replaceAll("_", " ")}
                </p>

                {isDelete && (
                    <p>
                        Are you sure you want to delete this
                        maintenance record?
                    </p>
                )}

                {isComplete && (
                    <FormItem>
                        <Input
                            id="performedBy"
                            label="Performed By"
                            value={performedBy}
                            required={true}
                            handleChange={e => setPerformedBy(e.target.value)}
                        />
                    </FormItem>
                )}

                {!isDelete && (
                    <FormItem>
                        <Input
                            id="notes"
                            label="Notes"
                            value={notes}
                            handleChange={e => setNotes(e.target.value)}
                        />
                    </FormItem>
                )}

                {error && (
                    <p className="form-error">{error}</p>
                )}

                <div className="form-operation">

                    <Button
                        id="submit-maintenance-action"
                        type="submit"
                        label={config.label}
                        disabled={isSubmitting}
                    />

                    <Button
                        id="close-maintenance-action"
                        label="Close"
                        handleClick={() => setSelectedAction(null)}
                        disabled={isSubmitting}
                    />

                </div>

            </form>

        </Modal>
    );
};

export default MaintenanceActionModal;
