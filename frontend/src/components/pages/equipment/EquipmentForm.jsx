import FormItem from "../../forms/FormItem.jsx"
import { useEffect, useRef, useState} from 'react';
import InputErrorMessage from '../../forms/inputs/InputErrorMessage.jsx'
import Button from '../../forms/inputs/Button.jsx'
import Input from '../../forms/inputs/Input.jsx'
import { useNavigate } from "react-router";

import Select from '../../forms/inputs/Select.jsx'
import GoBack from '../../common/GoBack.jsx'

import { useData } from '@context/DataContext';
import * as equipmentService from '@services/equipmentService';
import { equipmentTypeOptions, equipmentCategoryOptions} from "../../../constants/equipmentOptions.js";


const initialData = {
    name: '',
    assetTag: '',
    serialNumber: '',
    type: '',
    category: '',
    mobile: false,
    requiresCleaning: true,
    departmentId: '',
    currentRoomId: '',
    assignedPersonId: '',
};

const errorMessage ={
    equipmentNameRequired: 'Equipment Name is required.',
    assetTagRequired: 'Equipment Asset Tag is required.',
    serialNumberRequired: 'Equipment Serial Number is required.',
    typeRequired: 'Equipment type is required.',
    categoryRequired: 'Equipment Category is required.',
    departmentRequired: 'Owning Department is required.'

}




const EquipmentForm = ({equip, mode})=> {


    // check for edit form or add form
    const isEditable = mode === "edit";
    const isAdded = mode === "add";



    const [data, setData] = useState(isEditable ? {...equip} : {...initialData});

    const [hasErrors, setHasErrors] = useState(false)
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState(null);



    const inputRef = useRef(null);
    const navigate = useNavigate();
    const { departments, rooms, people } = useData();
    
    useEffect(() => {
        inputRef.current?.focus();
    }, []);

    const isValidForEdit = () => {
        return (
            data.name.trim() !== '' &&
            data.assetTag.trim() !== '' &&
            data.serialNumber.trim() !== '' &&
            data.type !== '' &&
            data.category !== ''
        );
    };
    
    const isValidForAdd = () => {
        return (
            isValidForEdit() &&
            data.departmentId !== ''

        );
    };

    const handleDataChange = (domEvent) => {
        const { id, value } = domEvent.target;

        setData((prevData) => ({
            ...prevData,
            [id]: value,
        }));
    };

    const handleDataCheckboxChange = (domEvent) => {
        const { id, checked } = domEvent.target;
        setData((prevData) => ({
            ...prevData,
            [id]:checked,
        }));
    };


    const handleGoToEquipmentListPage = (()=> {
        navigate("/equipmentList");
    })
    const handleGoToEquipmentDetailPage =(() => {
        navigate(`/equipment/details/${equip.id}`);
    })

    const departmentOptions = departments.map((d) => ({
        value: d.id,
        label: d.name
    }));

    const roomOptions = rooms.map((r) => ({
        value: r.id,
        label: `${r.departmentName} - ${r.name}`
    }));

    const personOptions = people
        .filter((p) => p.active)
        .map((p) => ({
            value: p.id,
            label: `${p.firstName} ${p.lastName}`
        }));
    
    const handleSubmit = async (domEvent) => {
        domEvent.preventDefault();

        if (isEditable && !isValidForEdit()) {
            setHasErrors(true);
            return;
        }

        if (isAdded && !isValidForAdd()) {
            setHasErrors(true);
            return;
        }

        setHasErrors(false);
        setError(null);
        setIsSubmitting(true);

        const request = {
            name: data.name.trim(),
            assetTag: data.assetTag.trim(),
            serialNumber: data.serialNumber.trim(),
            type: data.type,
            category: data.category
        };

        try {
            if (isEditable) {

                await equipmentService.updateEquipment(equip.id, request);

                navigate(`/equipment/details/${equip.id}`);

            } else {

                const newEquipment = {
                    ...request,
                    mobile: data.mobile,
                    requiresCleaning: data.requiresCleaning,
                    departmentId: Number(data.departmentId),
                    currentRoomId: data.currentRoomId ? Number(data.currentRoomId) : null,
                    assignedPersonId: data.assignedPersonId ? Number(data.assignedPersonId) : null
                };

                const result = await equipmentService.createEquipment(newEquipment);

                navigate(`/equipment/details/${result.id}`);
            }

        } catch (error) {
            setError(error.response?.data?.message || error.message);

        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <div className="equipForm-layout">
            <h2>{mode === "edit" ? "Edit Equipment" : "Add Equipment"}</h2>
            <h3>
                {isEditable
                    ? "Update equipment information"
                    : "Enter equipment information and current location"}
            </h3>
            
            <form 
                className="equipment-form"
                onSubmit={handleSubmit}
            >
                <div className="form-info">
                    <div className="form-primary">
                        <div className="basic-info">
                        <h3> Basic information.</h3>
                            <FormItem classes="equipment-name-field">
                                <Input 
                                    id="name"
                                    label="Equipment Name:"
                                    value={data.name}
                                    ref={inputRef}
                                    required={true}
            
                                    handleChange={handleDataChange}
                                />
                                <InputErrorMessage
                                    hasError={hasErrors && data.name.trim() ===''}
                                    msg={errorMessage['equipmentNameRequired']}
                                />

                            </FormItem>

                            <FormItem>
                                <Input 
                                    id="assetTag"
                                    label="Asset Tag:"
                                    value={data.assetTag}
                                    required={true}
                                    
                                    handleChange={handleDataChange}
                                />
                                <InputErrorMessage
                                    hasError={hasErrors && data.assetTag.trim() ===''}
                                    msg={errorMessage['assetTagRequired']}
                                />
                            </FormItem>
                            
                            <FormItem>
                                <Input 
                                    id="serialNumber"
                                    label="Serial Number:"
                                    value={data.serialNumber}
                                    required={true}
                                    
                                    handleChange={handleDataChange}
                                />
                                <InputErrorMessage
                                    hasError={hasErrors && data.serialNumber.trim() ===''}
                                    msg={errorMessage['serialNumberRequired']}
                                />
                            </FormItem>
                            <FormItem>
                                <Select 
                                    id="category"
                                    label="Category:"
                                    value={data.category}
                                    required={true}
                                    
                                    handleSelected={handleDataChange}
                                    selectList={equipmentCategoryOptions}
                                />
                                <InputErrorMessage
                                    hasError={hasErrors && data.category ===''}
                                    msg={errorMessage['categoryRequired']}
                                />
                            </FormItem>
                            <FormItem>
                                <Select
                                    id="type"
                                    label="Type:"
                                    value={data.type}
                                    required={true}
                                    
                                    handleSelected={handleDataChange}
                                    selectList={equipmentTypeOptions}
                                />
                                <InputErrorMessage
                                    hasError={hasErrors && data.type ===''}
                                    msg={errorMessage['typeRequired']}
                                />
                            </FormItem>
    
                        </div>
                        {isAdded && (
                            <div className="equipment-configuration">
                                <h3>Equipment configuration.</h3>

                                <FormItem>
                                    <label>
                                        <input
                                            id="mobile"
                                            type="checkbox"
                                            checked={data.mobile}
                                            onChange={handleDataCheckboxChange}
                                        />
                                        Mobile Equipment
                                    </label>
                                </FormItem>

                                <FormItem>
                                    <label>
                                        <input
                                            id="requiresCleaning"
                                            type="checkbox"
                                            checked={data.requiresCleaning}
                                            onChange={handleDataCheckboxChange}
                                        />
                                        Requires Cleaning
                                    </label>
                                </FormItem>
                            </div>
                        )}
                    </div>
                    {isAdded && (
                        <div className="location">

                            <h3>Location & responsibility.</h3>
                            <FormItem>
                                <Select 
                                    id="departmentId"
                                    label="Owning Department:"
                                    
                                    required={true}
                                    handleSelected={handleDataChange}
                                    value={data.departmentId}
                                    selectList={departmentOptions}
                                />
                                <InputErrorMessage
                                    hasError={hasErrors && data.departmentId ===''}
                                    msg={errorMessage['departmentRequired']}
                                />
                            </FormItem>

                            <FormItem>
                                <Select 
                                    id="currentRoomId"
                                    label="Current Room:"
                                    
                                    handleSelected={handleDataChange}
                                    value={data.currentRoomId}
                                    selectList={roomOptions}
                                />

                            </FormItem>
                            <FormItem>
                                <Select
                                    id="assignedPersonId"
                                    label="Assigned Person:"
                                    handleSelected={handleDataChange}
                                    value={data.assignedPersonId}
                                    selectList={personOptions}
                                />
                            </FormItem>

                        </div>
                    )}

                </div>
                    {error && (
                        <p className="form-error">{error}</p>
                    )}
                    
                    <div className="form-operation">
                    <Button id="submit" type="submit" label={isEditable ? "Save changes" : "Add Equipment"} disabled={isSubmitting}/>
                    {isEditable 
                        ? <GoBack text="Cancel Changes" handleClick={handleGoToEquipmentDetailPage} /> 
                        :<GoBack text="Cancel Changes" handleClick={handleGoToEquipmentListPage} />
                    }
                </div>
            </form>
        </div>

    )
}


export default EquipmentForm;