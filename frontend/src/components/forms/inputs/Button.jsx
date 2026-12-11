const Button = ({id, label, type="button", classes, handleClick,disabled = false})=>{
    return(
        <button id={id ? `${id}-button` : undefined} type={type} onClick={handleClick} className={classes} disabled={disabled}>
            {label}
        </button>
    )
}

export default Button;