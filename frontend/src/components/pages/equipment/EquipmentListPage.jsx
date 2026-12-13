import ErrorPage from "../../common/ErrorPage";
import LoadingPage from "../../common/LoadingPage";
import EquipmentTable from '@components/equipmentList/EquipmentTable.jsx';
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

    const roomOptions = rooms.map((r) => ({
    value: r.id,
    label: r.name
    }));

    const personOptions = people.map((p) => ({
        value: p.id,
        label: `${p.firstName} ${p.lastName} - ${p.departmentName}`
    }));


    // Equipment data
    const [equipmentPage, setEquipmentPage] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);
 
    // Search and filters
    // Search filters from Dashboard
    const filteredAvailability = searchParams.get("availability") || "";
    const filteredCleaningStatus = searchParams.get("cleaningStatus") || "";
    const filteredRepairStatus = searchParams.get("repairStatus") || "";

    const [data, setData] = useState({
        ...initialData,
        availability: filteredAvailability,
        cleaningStatus: filteredCleaningStatus,
        repairStatus: filteredRepairStatus
    });

    const [query, setQuery] = useState({
        ...initialQuery,
        availability: filteredAvailability || undefined,
        cleaningStatus: filteredCleaningStatus || undefined,
        repairStatus: filteredRepairStatus || undefined
    });

    const [showAdvancedFilters, setShowAdvancedFilters] = useState(Boolean(filteredCleaningStatus || filteredRepairStatus));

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

    // Pagination
    const handlePageChange = (newPage) => {
        setQuery((prevQuery) => ({
            ...prevQuery,
            page: newPage
        }));
    };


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
            <div className="main-content equipment-inventory">

                <div className="inventory-header">

                    <div>
                        <p className="inventory-eyebrow">
                            Inventory / 01
                        </p>

                        <h1>
                            Equipment Inventory<span>.</span>
                        </h1>

                        <p className="inventory-subtitle">
                            Find, locate and manage hospital equipment.
                        </p>
                    </div>
    
                    <Button
                        id="add-equipment"
                        label="+ Add Equipment"
                        handleClick={handleGoToEquipmentAddPage}
                        classes="primary-button"
                    />

                </div>

                <div className="equipment-layout">
                    <form className="equip-form" onSubmit={handleSubmit}>
                        <div className="basic-filters">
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
                        </div>
                        <div className="filter-actions">
                            <Button
                                id="advanced-filters"
                                label={showAdvancedFilters ? "Hide Advanced Filters" : "Advanced Filters"}
                                type="button"
                                classes="secondary-button"
                                handleClick={() => setShowAdvancedFilters((prev) => !prev)}
                            />

                            <Button
                                id="search"
                                label="Search"
                                type="submit"
                                classes="primary-button"
                            />

                            <Button
                                id="clear-filters"
                                label="Clear Filters"
                                handleClick={handleClear}
                                classes="secondary-button"
                            />
                        </div>

                        {showAdvancedFilters && (
                        <div className="advanced-filters">

                            <FormItem>
                                <Select
                                    id="category"
                                    label="Category"
                                    value={data.category}
                                    handleSelected={handleDataChange}
                                    selectList={equipmentCategoryOptions}
                                />
                            </FormItem>

                            <FormItem>
                                <Select
                                    id="mobile"
                                    label="Mobility"
                                    value={data.mobile}
                                    handleSelected={handleDataChange}
                                    selectList={mobilityOptions}
                                />
                            </FormItem>

                            <FormItem>
                                <Select
                                    id="currentRoomId"
                                    label="Current Room"
                                    value={data.currentRoomId}
                                    handleSelected={handleDataChange}
                                    selectList={roomOptions}
                                />
                            </FormItem>

                            <FormItem>
                                <Select
                                    id="assignedPersonId"
                                    label="Assigned Person"
                                    value={data.assignedPersonId}
                                    handleSelected={handleDataChange}
                                    selectList={personOptions}
                                />
                            </FormItem>

                            <FormItem>
                                <Select
                                    id="usageStatus"
                                    label="Usage Status"
                                    value={data.usageStatus}
                                    handleSelected={handleDataChange}
                                    selectList={usageStatusOptions}
                                />
                            </FormItem>

                            <FormItem>
                                <Select
                                    id="cleaningStatus"
                                    label="Cleaning Status"
                                    value={data.cleaningStatus}
                                    handleSelected={handleDataChange}
                                    selectList={cleaningStatusOptions}
                                />
                            </FormItem>

                            <FormItem>
                                <Select
                                    id="repairStatus"
                                    label="Repair Status"
                                    value={data.repairStatus}
                                    handleSelected={handleDataChange}
                                    selectList={repairStatusOptions}
                                />
                            </FormItem>

                        </div>
                    )}

                    </form>

  
                </div>
                <p>
                    {equipmentPage?.totalElements || 0} equipment found
                </p>

                {equipmentList.length === 0 ? (
                    <div>
                        <p>No equipment found. Try another keyword.</p>
                    </div>
                ) : (
                    <div className="equipment-table-container">
                        <EquipmentTable equipmentList={equipmentList} />
                    </div>

                )}
                {equipmentPage?.totalPages > 1 && (
                    <div className="equipment-pagination">

                        <Button
                            id="previous-page"
                            label="Previous"
                            classes="secondary-button"
                            disabled={equipmentPage.first}
                            handleClick={() =>
                                handlePageChange(equipmentPage.page - 1)
                            }
                        />

                        <span>
                            Page {equipmentPage.page + 1} of {equipmentPage.totalPages}
                        </span>

                        <Button
                            id="next-page"
                            label="Next"
                            classes="secondary-button"
                            disabled={equipmentPage.last}
                            handleClick={() =>
                                handlePageChange(equipmentPage.page + 1)
                            }
                        />

                    </div>
                )}
            </div>
        </main>
    )
}

export default EquipmentListPage;