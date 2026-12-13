import FormItem from "../forms/FormItem.jsx"
import InputErrorMessage from '../forms/inputs/InputErrorMessage.jsx'


import Input from '../forms/inputs/Input.jsx'


import Select from '../forms/inputs/Select.jsx'


const maintenanceTypeList = [
    "CALIBRATION",
    "CORRECTIVE",
    "INSPECTION",
    "PREVENTIVE"
];

const maintenanceErrorMessage = {
    maintenanceTypeRequired: "Maintenance Type is required.",
    scheduledAtRequired: "Scheduled Date is required.",
    requestedByRequired: "Requested By is required."
};

const MaintenanceForm = ({maintenanceData,setMaintenanceData,personOptions,hasErrors}) => {

    const handleMaintenanceChange = (domEvent)=>{
        const {id, value} = domEvent.target;
        setMaintenanceData((prevData)=>({
            ...prevData,
            [id]: value
        }))
    }


    return (
        <div className="maintenance-form-fields">

            <FormItem>
                <Select
                    id="maintenanceType"
                    label="Maintenance Type"
                    value={maintenanceData.maintenanceType}
                    handleSelected={handleMaintenanceChange}
    
                    selectList={maintenanceTypeList}
                />
                <InputErrorMessage 
                    hasError={hasErrors && maintenanceData.maintenanceType === ""}
                    msg={maintenanceErrorMessage['maintenanceTypeRequired']}
                />
            </FormItem>
            <FormItem>
                <Select
                    id="requestedByPersonId"
                    label="Requested By"
                    value={maintenanceData.requestedByPersonId}
                    handleSelected={handleMaintenanceChange}
                    selectList={personOptions}
                />

                <InputErrorMessage
                    hasError={
                        hasErrors &&
                        !(Number(maintenanceData.requestedByPersonId) > 0)
                    }
                    msg={maintenanceErrorMessage.requestedByRequired}
                />
            </FormItem>
            <FormItem>
                <Input
                    id="scheduledAt"
                    label="Scheduled At"
                    type="datetime-local"
     
                    value={maintenanceData.scheduledAt}
                    handleChange={handleMaintenanceChange}
                />
                <InputErrorMessage 
                    hasError={hasErrors && maintenanceData.scheduledAt === ""}
                    msg={maintenanceErrorMessage['scheduledAtRequired']}
                />
            </FormItem>


            <FormItem>
                <Input
                    id="description"
                    label="Description"
                    value={maintenanceData.description}
                    handleChange={handleMaintenanceChange}
                />
            
            </FormItem>
            <FormItem>
                <Input
                    id="notes"
                    label="Notes"
                    value={maintenanceData.notes}
                    handleChange={handleMaintenanceChange}
                />
            </FormItem>
        </div>

        )
}

export default MaintenanceForm;