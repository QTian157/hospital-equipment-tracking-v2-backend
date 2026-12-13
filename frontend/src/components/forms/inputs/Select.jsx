const Select = ({id, label, handleSelected, ref, required, value, selectList, disabled})=>{
    return (
        <div className="select">
            <h2>{label}{required && '*'}</h2>
            <select
                id={id}
                name={label}
                value={value}
                onChange={handleSelected}
                ref={ref} 
                disabled={disabled}
            >
                <option value="">Select a {label}</option>
                {selectList.map((e)=> {

                    const optionValue = typeof e === "object" ? e.value : e;
                    const optionLabel = typeof e === "object" ? e.label : e;

                    return (
                        <option key={optionValue} value={optionValue}>
                            {optionLabel}
                        </option>
                    )
                })}
            </select>
        </div>
    )
}

export default Select;