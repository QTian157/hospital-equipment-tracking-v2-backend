import EquipmentRow from '../pages/equipment/EquipmentRow.jsx'
const EquipmentTable = ({equipmentList})=>{

    return (
        <table className="equipment-table">
            <thead>
                <tr>
                    <th>EQUIPMENT</th>
                    <th>OWNING DEPARTMENT</th>
                    <th>CURRENT LOCATION</th>
                    <th>MOBILITY</th>
                    <th>LIFECYCLE</th>
                    <th>AVAILABILITY</th>
                    <th>ASSIGNED TO</th>
                    <th>ACTION</th>
                </tr>
            </thead>
            <tbody>

                {equipmentList.map((e)=><EquipmentRow key={e.id} equip={e}/>)}
            </tbody>
        </table>
    )
}

export default EquipmentTable;