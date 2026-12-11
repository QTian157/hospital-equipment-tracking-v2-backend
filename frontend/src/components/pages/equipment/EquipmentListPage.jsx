import ErrorPage from "../ErrorPage";
import LoadingPage from "../LoadingPage";
import EquipmentTable from './EquipmentTable.jsx';
import { useNavigate, useSearchParams} from 'react-router';

import { useEffect, useState} from 'react'
import Input from '../../forms/inputs/Input.jsx'
import Select from '../../forms/inputs/Select.jsx'

import { useData } from "../../../context/DataContext.jsx";

import {
    equipmentTypeOptions,
    equipmentCategoryOptions,
    mobilityOptions,
    availabilityOptions,
    usageStatusOptions,
    cleaningStatusOptions,
    repairStatusOptions
} from "../../../constants/equipmentOptions.js";

import Button from "../../forms/inputs/Button.jsx";

import FormItem from "../../forms/FormItem.jsx"

import * as equipmentService from '@services/equipmentService';



const initialData = {
    keyword: "",
    departmentId: "",
    type: "",
    availability: "",
    category: "",
    mobile: "",
    currentRoomId: "",
    assignedPersonId: "",
    usageStatus: "",
    cleaningStatus: "",
    repairStatus: ""
};

const initialQuery = {
    page: 0,
    size: 20,
    sortBy: "name",
    sortDir: "asc"
};



const EquipmentListPage = () =>{

    const navigate = useNavigate();
    const [searchParams, setSearchParams] = useSearchParams();

    // Reference data
    const { departments, rooms, people } = useData();

    const departmentOptions = departments.map((d) => ({
        value: d.id,
        label: d.name
    }));


    // Equipment data
    const [equipmentPage, setEquipmentPage] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);
 
    // Search and filters

    const [data, setData] = useState({ ...initialData });
    const [query, setQuery] = useState({ ...initialQuery });

    // Fetch equipment
    useEffect(() => {

        const fetchEquipment = async () => {
            setIsLoading(true);
            setError(null);

            try {
                const data = await equipmentService.searchEquipment(query);

                setEquipmentPage(data);

            } catch (error) {
                setError(
                    error.response?.data?.message ||
                    error.message
                );

            } finally {
                setIsLoading(false);
            }
        };

        fetchEquipment();

    }, [query]);

    // Navigation
    const handleGoToEquipmentAddPage = () => {
        navigate('/equipment/add');
    };


    // search filter for dashboard

    const handleDataChange = (domEvent) => {
        const { id, value } = domEvent.target;
        setData((prevData) => ({
            ...prevData,
            [id]: value,
        }));
    };
    


    const handleSubmit = (domEvent)=>{
        domEvent.preventDefault();

        setQuery((prevQuery) => ({
            ...prevQuery,
            keyword: data.keyword.trim() || undefined,
            departmentId: data.departmentId || undefined,
            type: data.type || undefined,
            availability: data.availability || undefined,
            category: data.category || undefined,
            mobile: data.mobile || undefined,
            currentRoomId: data.currentRoomId || undefined,
            assignedPersonId: data.assignedPersonId || undefined,
            usageStatus: data.usageStatus || undefined,
            cleaningStatus: data.cleaningStatus || undefined,
            repairStatus: data.repairStatus || undefined,
            page: 0
        }));
    }

    const handleClear = ()=>{

        setData({...initialData});
        setSearchParams({});
        setQuery({ ...initialQuery });
    }


    if (isLoading) {
        return (<LoadingPage dataName={'equipmentList'}/>)
    }else if (error) {
        return (
        <ErrorPage>
            {error}
        </ErrorPage>
        )
    }



    const equipmentList = equipmentPage?.data || [];





    return (
        <main >
            <div className="main-content">
                <h1>
                    Equipment Inventory
                </h1>
                <div className="equipment-layout">
                    <form className="equip-form" onSubmit={handleSubmit}>
                        <FormItem>
                            <Input 
                                id="keyword"
                                label="Search Equipment"
                                value={data.keyword}
                                // ref={isAdded ? inputRef : null}
                                required={false}
                                handleChange={handleDataChange}
                            />
                        </FormItem>
                        <FormItem>
                        <Select
                            id="departmentId"
                            label="Owning Department"
                            value={data.departmentId}
                            required={false}
                            handleSelected={handleDataChange}
                            selectList={departmentOptions}
                        />
                        </FormItem>
                        <FormItem>
                            <Select 
                                id="type"
                                label="Equipment Type"
                                value={data.type}
                                required={false}
                                handleSelected={handleDataChange}
                                selectList={equipmentTypeOptions}
                            />
                        </FormItem>
                        <FormItem>
                            <Select 
                                id="availability"
                                label="Availability"
                                value={data.availability}
                                required={false}
                                handleSelected={handleDataChange}
                                selectList={availabilityOptions}
                            />
                        </FormItem>

                        <Button id="search" label='Search' type="submit" classes={'primary-button'} />
                        {/* Clear Filters / Reset Search */}
                        <Button id='clear-filters' label='Clear Filters' handleClick={handleClear} classes={'secondary-button'}/>
                    </form>
                    <div>
                        <Button id='add-equipment' label='Add Equipment' handleClick={handleGoToEquipmentAddPage} classes={'primary-button'}/>
                    </div>
                </div>
                <p>
                    {equipmentPage?.totalElements || 0} equipment found
                </p>

                {equipmentList.length === 0 ? (
                    <div>
                        <p>No equipment found. Try another keyword.</p>
                    </div>
                ) : (
                    <EquipmentTable equipmentList={equipmentList} />
                )}
            </div>
        </main>
    )
}

export default EquipmentListPage;